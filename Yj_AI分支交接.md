# ExpiryHeroAI · Yj 的 AI 模块交接

Yj 的模块提供两个功能。菜单 **9 · AI recipe** 根据库存推荐菜谱，菜单 **10 · AI waste advice** 根据最近七天的使用和丢弃金额给出建议。两者共用一个 ILMU 请求入口，断网或没有密钥时仍可演示。下文路径均从包含 `.git` 的仓库根目录起算。

## 交付文件

| 仓库相对路径 | 负责内容 |
| --- | --- |
| `ExpiryHeroAI/src/expiryhero/AIHelper.java` | 唯一公开业务方法 `String ask(String prompt) throws AIServiceException`。读取密钥和模型，向固定 ILMU 地址发送 POST。回复中的中文可以直接用 UTF-8 传来，也可以用四位十六进制转义传来。 |
| `ExpiryHeroAI/src/expiryhero/AIServiceException.java` | 表示配置缺失、网络超时、HTTP 失败或回复无法读取。调用端捕获这一异常，然后生成本地建议。 |
| `ExpiryHeroAI/src/expiryhero/AIFeature.java` | 抽象父类。普通方法 `run()` 调用子类的 `buildPrompt()`，尝试在线请求，失败时调用子类的 `offlineAnswer()`，最后用子类的 `featureName()` 标注功能并写日志。 |
| `ExpiryHeroAI/src/expiryhero/RecipeFeature.java` | 用 `new RecipeFeature(inventory)` 创建，负责按类型提醒期筛选库存、构造菜谱提示和本地菜式。 |
| `ExpiryHeroAI/src/expiryhero/WasteAdviceFeature.java` | 用 `new WasteAdviceFeature(waste)` 创建，负责本周账本提示和三条本地浪费建议。 |
| `ExpiryHeroAI/config.example.txt` | 可提交的空密钥模板，包含 `API_KEY=` 和默认模型 `MODEL=ilmu-mini-v3.3`。 |

## 与组员代码的连接

- 主程序加载 `InventoryManager` 并建立 `WasteTracker(inventory)`。两个字段 `app.recipe`、`app.wasteAdvice` 都声明为 `AIFeature` 类型，分别存入菜谱和浪费建议子类。菜单 9 调用 `app.recipe.run()`，菜单 10 调用 `app.wasteAdvice.run()`。运行时按实际子类选择三个抽象方法的实现，因而两个菜单共用同一套联网与日志流程。
- 菜谱依赖 `InventoryManager.sortedItems()`、`getItemCount()` 以及 `GroceryItem.getName()`、`getQuantity()`、`getDaysUntilExpiry()`、`getWarningDays()`。程序按日期从近到远取最多三批，数量须大于零，剩余天数须在 0 至该类型提醒天数之间，两个边界均包含。每批的提醒天数取自对象，当前 Fresh 为 2 天、Packaged 为 3 天、Frozen 为 7 天。
- 浪费建议先调用 `WasteTracker.weeklyReport()` 从 `waste_log.txt` 统计最近七天。可联网时把本次报告传给 ILMU，离线时从同次统计的 `weeklyUsed()` 和 `weeklyWasted()` 取 RM 金额，据此给出购买、用餐及下周比较三条建议。
- 两个功能都先构造提示，再调用 `AIHelper.ask(prompt)`。它先读密钥，缺密钥就返回指定的离线原因。有密钥但提示为空时，返回 `No ingredients to send to ILMU.`。这两种情况都在建立 HTTP 连接之前结束。父类捕获异常并生成本地回答。
- `readContent()` 用 `indexOf` 找到回复的 `content` 字段，用 `substring` 从冒号后取值，再逐个字符读到结束引号。`readUnicode()` 核对四个十六进制数字，再用 `Integer.parseInt(digits, 16)` 转成一个 Java `char`。`\u83DC` 得到“菜”。遇到 `\uD83E\uDD66` 时，程序依次追加两个 `char`，屏幕就会显示 🥦。数字不合法或转义截断时，程序显示回复无法读取并给出本地建议。
- 两个功能把时间、来源、功能名和完整回答追加到 `ai_log.txt` 后才返回。空提示标为 `Local inventory check`，其他离线结果标为 `Offline rules`，可读的在线回复标为 `ILMU online`。若日志写入失败，界面会收到 `IOException`。

## 评审机配置

1. 使用 JDK 17 或兼容版本。在 NetBeans 中打开含 `build.xml` 的内层 `ExpiryHeroAI` 项目。按项目运行时，在该项目的工作目录放 `config.txt`。从命令行启动时，工作目录就是运行 `java` 时所在的文件夹；`groceries.txt` 和 `ai_log.txt` 也会写在那里。
2. 离线演示可直接运行。需要联网时，把 `config.example.txt` 复制为运行目录中的 `config.txt`，仅在本机编辑 `API_KEY=` 后面的值。默认模型可用本组账号有权访问的模型名覆盖。
3. 请求目的地固定为 `https://api.ilmu.ai/v1/chat/completions`，使用 Bearer 鉴权。连接超时 5 秒，等待回复超时 15 秒。菜谱请求含筛选出的名称、数量和剩余天数；浪费建议请求含七天汇总。配置和鉴权细节见 [ILMU 官方 Quickstart](https://docs.ilmu.ai/docs/getting-started/quickstart.md)。

## 验证步骤

**检查五个类及其依赖能否编译。** 在仓库根目录打开 PowerShell，执行以下命令。输出放在新建的临时目录里。

```powershell
$sourceDir = (Resolve-Path '.\ExpiryHeroAI\src').Path
$classDir = Join-Path $env:TEMP ("expiryhero-classes-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $classDir | Out-Null
javac --release 17 -Xlint:all -Werror -encoding UTF-8 -sourcepath $sourceDir -d $classDir "$sourceDir\expiryhero\RecipeFeature.java" "$sourceDir\expiryhero\WasteAdviceFeature.java"
```

**按真实菜单验证。** 可在 NetBeans 中 Run Project。也可在同一个 PowerShell 窗口运行下列命令，让编译好的控制台在新的空测试厨房启动，便于重做相同案例。需要库存、浪费和菜单模块已整合到当前工作副本。

```powershell
javac --release 17 -Xlint:all -Werror -encoding UTF-8 -sourcepath $sourceDir -d $classDir "$sourceDir\expiryhero\ConsoleApp.java"
$kitchenDir = Join-Path $env:TEMP ("expiryhero-kitchen-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $kitchenDir | Out-Null
Push-Location $kitchenDir
try { java -cp $classDir expiryhero.ConsoleApp }
finally { Pop-Location }
```

**两分钟示范。** 在全新的空测试厨房依次输入 `15`、`2`、`9`、`10`、`0`。图形界面可以在 Dashboard 点击 **Load demo kitchen**，再点击相应的 AI 按钮。第 15 项会写入五批食材和两笔示范记录。Spinach 昨天到期，Tofu 和 Bread 分别在一天、两天后到期，Peas 和 Rice 分别还有八天、十天。没有密钥时，菜单 9 推荐先用 Tofu，列出 Tofu 和 Bread；菜单 10 根据已食用的一份豆腐 RM 3.50 和已丢弃的一份菠菜 RM 1.50 给出三条建议。以下手动案例从另一份空测试厨房开始。

| 检查点 | 在空测试厨房的操作 | 预期结果 |
| --- | --- | --- |
| 空库存 | 在没有配置文件的空测试厨房直接选 9。再用含非空演示值的 `API_KEY` 在同一空厨房重试，之后移走演示配置。 | 两次均显示 `Local inventory check` 和没有合格食材的说明。首次显示 `AI is offline (no API key in config.txt). Showing a local suggestion instead.`，第二次显示 `No ingredients to send to ILMU.`。两次均无 HTTP 请求。 |
| 日期边界 | 选 1 添加两批：`Eggs`，Packaged，3 件，今天，RM 1.15/件；`Bread`，Fresh，2 件，今天之后第 2 天，RM 2.45/件。再添加一批昨天到期的食材和一批今天之后第 3 天到期的 Fresh 食材。 | 选 9 时只有 Eggs 和 Bread 进入建议。今天及 Fresh 的第 2 天均能入选。 |
| 无密钥回退 | 保持测试厨房中没有 `config.txt`，选 9。把空模板复制为 `config.txt` 后再选一次 9。 | 两次均显示 `AI is offline (no API key in config.txt). Showing a local suggestion instead.`、`Offline rules` 来源、Egg toast 做法和两批食材。 |
| 只有一批合格食材 | 在单独的空测试厨房只添加在提醒期内的 Bread，保持离线并选 9。 | 输出 `Toast fingers`。换成仅有的 Firm tofu 或 Kangkung，分别得到 `Pan-warmed tofu` 或 `Simple cooked greens`。 |
| 浪费建议及账本依据 | 选 6 记录食用 1 件 Eggs，再选 7 记录丢弃 1 件 Bread，选 10。 | 输出来源为 `Offline rules`，功能名为 `Waste advice`，显示 RM 1.15 已使用、RM 2.45 已丢弃，以及三条建议。 |
| 对照日志 | 选 0 退出。若使用上述临时目录命令，在原 PowerShell 执行 `Get-Content -Encoding UTF8 (Join-Path $kitchenDir 'ai_log.txt')`。 | 刚才的库存检查、离线菜谱和离线建议均有时间及功能名，正文与界面一致。 |
| 真实在线模式 | 在同一测试厨房放入含有效密钥的 `config.txt`，再次从该目录启动，分别选 9 和 10。 | HTTP 200 且回答可读时，显示并记录 `ILMU online`；服务拒绝请求或超时时，显示原因并返回本地方案。真实模型的具体措辞会变化。 |

本机回环 HTTP 服务使用测试密钥验证了原始中文、四位十六进制转义、emoji、引号、反斜杠和换行。错误回复包括转义截断、无效数字、未知转义和缺右引号。服务返回 HTTP 401、回复内容为空和等待 15 秒超时的情况也已测试。两条菜单的离线建议及其日志用实际库存与账本核对。真实 ILMU 账号仍需用团队密钥验证。

## 在 feature-ai 上选择性暂存

仓库根 `.gitignore` 已列出 `config.txt`、`ai_log.txt`、`groceries.txt`、`waste_log.txt`、`progress.txt`、`report.txt` 和生成目录。ignore 规则对已跟踪文件不会自动生效。可以先用 `git check-ignore -v -- ExpiryHeroAI/config.txt ExpiryHeroAI/ai_log.txt` 核对本地路径的规则，再以 `git ls-files -- ExpiryHeroAI/config.txt ExpiryHeroAI/ai_log.txt` 检查这两项是否已被跟踪。

以下命令供 Yj 在自己的 `feature-ai` 工作副本中使用。先用 `git branch --show-current` 核对分支，再用 `git diff --cached --name-only` 查看是否已有其他人的暂存内容。如果第二轮修改已提交到本地课程分支，且下列目标路径没有个人待保留的改动，可从该分支取回五个类和一个空模板。若第二轮修改仍在工作目录中，可逐文件复制到独立的 `feature-ai` 工作副本。已有同名改动时，先在 GitHub Desktop 对照后逐文件合入。

```powershell
$module = "ExpiryHeroAI/src/expiryhero"
$files = @("$module/AIHelper.java", "$module/AIServiceException.java", "$module/AIFeature.java",
    "$module/RecipeFeature.java", "$module/WasteAdviceFeature.java", "ExpiryHeroAI/config.example.txt")
git restore --source=feature/simple-course-version --worktree -- @files
```

确认文件无误后，在同一个 PowerShell 窗口按上述清单选择本模块文件。如果目标分支已跟踪上一版 `MealPlanner.java`，还要同步该文件的删除；可以先用 `git ls-files -- "$module/MealPlanner.java"` 查看是否存在已跟踪的旧版。

```powershell
git add -- @files
git diff --cached --name-only
git diff --cached --check
```

如果组长希望交接说明也随分支提交，再单独运行 `git add -- Yj_AI分支交接.md`。仓库根 `.gitignore` 由整合者维护；分支如尚无上述规则，先在该分支的根 .gitignore 单独补上 config.txt 和 ai_log.txt 两行，再放入真实配置；用 git add -p -- .gitignore 单独暂存这两行供整合者审阅。合并后按上面的菜单测试重新验证入口与两项功能。
