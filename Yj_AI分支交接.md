# ExpiryHeroAI · Yj 的 AI 模块交接

Yj 负责三个功能。菜单 **9 · AI recipe** 根据库存推荐菜谱，**10 · AI waste advice** 根据最近七天的使用和丢弃金额给出建议，**16 · Share food with community** 让学生为室友或社区群起草剩余食材分享消息。三者共用一个 ILMU 请求入口，断网或没有密钥时仍可演示。下文路径均从包含 `.git` 的仓库根目录起算。

## 交付文件

| 仓库相对路径 | 负责内容 |
| --- | --- |
| `ExpiryHeroAI/src/expiryhero/AIHelper.java` | 唯一公开业务方法 `String ask(String prompt) throws AIServiceException`。读取密钥和模型，向固定 ILMU 地址发送 POST。回复中的中文可以直接用 UTF-8 传来，也可以用四位十六进制转义传来。 |
| `ExpiryHeroAI/src/expiryhero/AIServiceException.java` | 表示配置缺失、网络超时、HTTP 失败或回复无法读取。调用端捕获这一异常，然后生成本地建议。 |
| `ExpiryHeroAI/src/expiryhero/AIFeature.java` | 抽象父类。普通方法 `run()` 调用子类的 `buildPrompt()`，尝试在线请求，失败时调用子类的 `offlineAnswer()`，最后用子类的 `featureName()` 标注功能并写日志。 |
| `ExpiryHeroAI/src/expiryhero/RecipeFeature.java` | 用 `new RecipeFeature(inventory)` 创建，负责按类型提醒期筛选库存、构造菜谱提示和本地菜式。 |
| `ExpiryHeroAI/src/expiryhero/WasteAdviceFeature.java` | 用 `new WasteAdviceFeature(waste)` 创建，负责本周账本提示和三条本地浪费建议。 |
| `ExpiryHeroAI/src/expiryhero/ShareMessageFeature.java` | 第三个 AI 子类。学生选收件人后，从库存挑最多三批尚未过期的临期食材，生成含数量、日期和检查提醒的英文草稿。草稿同时保存在分享清单。 |
| `ExpiryHeroAI/config.example.txt` | 可提交的空密钥模板，包含 `API_KEY=` 和默认模型 `MODEL=ilmu-mini-v3.3`。 |

## 与组员代码的连接

- `ExpiryHeroAI` 创建三个实际对象。`app.recipe` 和 `app.wasteAdvice` 声明为 `AIFeature`。`app.share` 声明为 `ShareMessageFeature`，这样界面可先调用它特有的 `setAudience`。三者随后都调用从 `AIFeature` 继承的 `run()`。父类执行到 `buildPrompt()`、`offlineAnswer()` 等方法时，Java 根据当前对象选中对应子类的实现。结果分别是菜谱、三条浪费建议和可复制的社区消息。
- 菜谱与分享共用 `InventoryManager.findExpiringLots(GroceryItem[] results)`。组员整合时须同时提供这个库存方法。它先按日期排序，再把最早且状态为 `Expiring Soon` 的批次写入调用方的三格数组，返回填入数量。所有在库批次数量至少为一。今天及各类型提醒期的最后一天都可以选入，过去日期排除。Fresh、Packaged、Frozen 的提醒期分别为 2、3、7 天。
- 浪费建议先调用 `WasteTracker.weeklyReport()` 从 `waste_log.txt` 统计最近七天。可联网时把本次报告传给 ILMU，离线时从同次统计的 `weeklyUsed()` 和 `weeklyWasted()` 取 RM 金额，据此给出购买、用餐及下周比较三条建议。
- 三个功能都先构造提示，再调用 `AIHelper.ask(prompt)`。它先读密钥，缺密钥就返回指定的离线原因。有密钥但提示为空时，返回 `No ingredients to send to ILMU.`。这两种情况都在建立 HTTP 连接之前结束。父类捕获异常并生成本地回答。
- 三个功能把时间、来源、功能名和完整回答追加到 `ai_log.txt` 后才返回。空提示标为 `Local inventory check`，其他离线结果标为 `Offline rules`，可读的在线回复标为 `ILMU online`。若日志写入失败，界面会收到 `IOException`。

## 社区分享怎样运行

1. `setAudience(choice)` 把 1 或 2 记为 `roommates` 或 `community group`。控制台用 0 取消，GUI 可点 Cancel。界面取消后直接返回，库存、分享清单和 AI 日志都保持原状。
2. `buildPrompt()` 取得筛选结果，调用 `offerText()` 用循环列出每批名称、数量和包装日期。给 ILMU 的要求是用英文写一条友好的免费分享消息，约对方联系取货，使用实际食材，也避免虚构取货地址或保证食用安全。
3. `offlineAnswer()` 直接用同一个食材列表生成英文消息。`finishAnswer(answer)` 会在在线与离线正文后都加上请收件人自己检查食物状况和储存历史的提醒。它把换行整理为空格，每次在 `share_list.txt` 末尾写一行 `YYYY-MM-DD|message`，日期后的第一个 `|` 是分隔符。没有合格食材时只给界面和 AI 日志一条库存说明，跳过分享清单。
4. `AIFeature.run()` 将来源、需要时的离线原因与最终文字一起交给 `saveLog`，再返回给界面。`share_list.txt` 只保留可供转发的正文。一条草稿没有扣库存，也没有向任何人发送消息；学生自行决定是否转发。

## Yj 现场讲解：readContent 怎样读完一条回复

可以用这条小回复在纸上走一遍。JSON 里的反斜杠是传输用的字符，下面的例子按原文书写。

```json
{"choices":[{"message":{"content":"A\n\u83DC\"B"}}]}
```

1. **找到正文开头。** `indexOf("\"content\"")` 找键，再找它后面的冒号。`substring(colon + 1).trim()` 去掉冒号前面的部分和两端空白。值开头应当是双引号。找不到键、冒号或开始引号，就抛出 `AIServiceException`。
2. **从下标 1 起逐个读。** 下标 0 是开始引号。`for` 每次读一个 `letter`。普通的 `A`、`B` 直接加进 `answer`。遇到正文的结束引号就返回累积的文字。空白回答和没有结束引号都走离线处理。
3. **反斜杠告诉程序多看一个字符。** 遇到 `\` 时把 `i` 加一。`readEscape` 把 `n`、`r`、`t` 分别变成换行、回车、制表符。其他字符直接留下，所以 `\"` 得到一个显示用的引号，`\\` 得到一个反斜杠，`\/` 得到斜杠，`\b` 和 `\f` 得到字母 b 和 f。这个引号已在本次循环处理，不会结束正文。
4. **小写 u 后面读四位。** 若后面还有四个字符，`substring(i + 1, i + 5)` 取出它们。`readUnicode` 用 `Integer.parseInt(digits, 16)` 按十六进制读数，再转成 `char`。例子中的 `83DC` 就是“菜”。`i += 4` 跳过用过的四位；后续循环从下一字符继续。四位不够或转换失败都会触发离线回退。
5. **对照结果。** 显示文字的第一行是 `A`，第二行是 `菜"B`。`AIFeature.run` 给整条回答标注来源，`saveLog` 把相同文字写入 `ai_log.txt`。学习时可以把示例里的 `83DC` 换成 `8C46`，观察“菜”变成“豆”。

`ask` 先调用 `readSetting("API_KEY", "")`，有密钥、有问题才查可选的 `MODEL`。配置很短，每次查一个设置都从文件开头读起。未配模型时使用 `ilmu-mini-v3.3`。`send` 和 `quote` 负责发请求，上面的三个读取方法只处理返回的正文。

## 评审机配置

1. 使用 JDK 17 或兼容版本。在 NetBeans 中打开含 `build.xml` 的内层 `ExpiryHeroAI` 项目。按项目运行时，在该项目的工作目录放 `config.txt`。从命令行启动时，工作目录就是运行 `java` 时所在的文件夹；`groceries.txt` 和 `ai_log.txt` 也会写在那里。
2. 离线演示可直接运行。需要联网时，把 `config.example.txt` 复制为运行目录中的 `config.txt`，仅在本机编辑 `API_KEY=` 后面的值。默认模型可用本组账号有权访问的模型名覆盖。
3. 请求目的地固定为 `https://api.ilmu.ai/v1/chat/completions`，使用 Bearer 鉴权。连接超时 5 秒，等待回复超时 15 秒。菜谱请求含筛选出的名称、数量和剩余天数；浪费建议请求含七天汇总；分享请求含目标群体及最多三批食材的名称、数量和打印日期。配置和鉴权细节见 [ILMU 官方 Quickstart](https://docs.ilmu.ai/docs/getting-started/quickstart.md)。

## 验证步骤

**检查六个类及其依赖能否编译。** 在仓库根目录打开 PowerShell，执行以下命令。输出放在新建的临时目录里。

```powershell
$sourceDir = (Resolve-Path '.\ExpiryHeroAI\src').Path
$classDir = Join-Path $env:TEMP ("expiryhero-classes-" + [guid]::NewGuid())
New-Item -ItemType Directory -Path $classDir | Out-Null
javac --release 17 -Xlint:all -Werror -encoding UTF-8 -sourcepath $sourceDir -d $classDir "$sourceDir\expiryhero\RecipeFeature.java" "$sourceDir\expiryhero\WasteAdviceFeature.java" "$sourceDir\expiryhero\ShareMessageFeature.java"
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

**两分钟示范。** 在全新的空测试厨房依次输入 `15`、`2`、`9`、`10`、`16`、`2`、`0`。图形界面可以在 Dashboard 点击 **Load demo kitchen**，再点击相应的 AI 按钮。第 15 项会写入五批食材和两笔示范记录。Spinach 昨天到期，Tofu 和 Bread 分别在一天、两天后到期，Peas 和 Rice 分别还有八天、十天。没有密钥时，菜单 9 推荐先用 Tofu，列出 Tofu 和 Bread；菜单 10 根据已食用的一份豆腐 RM 3.50 和已丢弃的一份菠菜 RM 1.50 给出三条建议。菜单 16 选择 2 后会生成给社区群的英文消息，并列出豆腐和面包的数量、日期。以下手动案例从另一份空测试厨房开始。

| 检查点 | 在空测试厨房的操作 | 预期结果 |
| --- | --- | --- |
| 空库存 | 在没有配置文件的空测试厨房直接选 9。再用含非空演示值的 `API_KEY` 在同一空厨房重试，之后移走演示配置。 | 两次均显示 `Local inventory check` 和没有合格食材的说明。首次显示 `AI is offline (no API key in config.txt). Showing a local suggestion instead.`，第二次显示 `No ingredients to send to ILMU.`。两次均无 HTTP 请求。 |
| 日期边界 | 选 1 添加两批：`Eggs`，Packaged，3 件，今天，RM 1.15/件；`Bread`，Fresh，2 件，今天之后第 2 天，RM 2.45/件。再添加一批昨天到期的食材和一批今天之后第 3 天到期的 Fresh 食材。 | 选 9 时只有 Eggs 和 Bread 进入建议。今天及 Fresh 的第 2 天均能入选。 |
| 无密钥回退 | 保持测试厨房中没有 `config.txt`，选 9。把空模板复制为 `config.txt` 后再选一次 9。 | 两次均显示 `AI is offline (no API key in config.txt). Showing a local suggestion instead.`、`Offline rules` 来源、Egg toast 做法和两批食材。 |
| 只有一批合格食材 | 在单独的空测试厨房只添加在提醒期内的 Bread，保持离线并选 9。 | 输出 `Toast fingers`。换成仅有的 Firm tofu 或 Kangkung，分别得到 `Pan-warmed tofu` 或 `Simple cooked greens`。 |
| 浪费建议及账本依据 | 选 6 记录食用 1 件 Eggs，再选 7 记录丢弃 1 件 Bread，选 10。 | 输出来源为 `Offline rules`，功能名为 `Waste advice`，显示 RM 1.15 已使用、RM 2.45 已丢弃，以及三条建议。 |
| 对照日志 | 选 0 退出。若使用上述临时目录命令，在原 PowerShell 执行 `Get-Content -Encoding UTF8 (Join-Path $kitchenDir 'ai_log.txt')`。 | 刚才的库存检查、离线菜谱和离线建议均有时间及功能名，正文与界面一致。 |
| 分享给室友或社区 | 在新厨房选 15，然后选 16 → 1。重启后选 16 → 2。再选 16 → 0 取消。 | `share_list.txt` 有两条带日期的英文消息，两条都只含当日合格食材，提醒对方检查状况；ai_log.txt 可找到两条完整界面回答。取消时两份文件行数均不变。 |
| 无可分享食材 | 在空厨房直接选 16 → 2；也可只添加一批昨天到期的食材后再试。 | 输出 `Local inventory check` 和没有合格食材的说明。ai_log.txt 记录本次检查，分享清单没有新草稿。 |
| 真实在线模式 | 在同一测试厨房放入含有效密钥的 `config.txt`，再次从该目录启动，分别选 9、10 和 16。 | HTTP 200 且回答可读时，显示并记录 `ILMU online`；服务拒绝请求或超时时，显示原因并返回本地方案。真实模型的具体措辞会变化。 |

本机回环 HTTP 服务使用测试密钥验证了原始中文、四位十六进制转义、emoji、引号、反斜杠和换行。另测了回车、制表符和原样保留的 b、f、斜杠、未知字符 q。转义截断、无效十六进制或缺右引号会触发本地回答。服务返回 HTTP 401、回复内容为空和等待 15 秒超时的情况也已测试。三条菜单的离线内容及其日志用实际库存与账本核对。分享功能还用本机 HTTP 200、401 实测了在线换行和离线原因的保存位置。真实 ILMU 账号仍需用团队密钥验证。

## 在 feature-ai 上选择性暂存

组内 Step 4 给 Yj 分配 `feature-ai`，所发清单该行未勾选。本机已能看到同名本地分支。第五轮的社区分享代码保存在课程整合分支。四人完整分支名与原始勾选状态见[分工与讲解](分工与讲解.md)。

仓库根 `.gitignore` 已列出 `config.txt`、`ai_log.txt`、`groceries.txt`、`waste_log.txt`、`progress.txt`、`report.txt` 等运行文件和生成目录。ignore 规则对已跟踪文件不会自动生效。可以先用 `git check-ignore -v -- ExpiryHeroAI/config.txt ExpiryHeroAI/ai_log.txt` 核对本地路径的规则，再以 `git ls-files -- ExpiryHeroAI/config.txt ExpiryHeroAI/ai_log.txt` 检查这两项是否已被跟踪。

以下命令供 Yj 在自己的 `feature-ai` 工作副本中使用。先用 `git branch --show-current` 核对分支，再用 `git diff --cached --name-only` 查看是否已有其他人的暂存内容。确认下列目标路径没有个人待保留的改动后，可从本地课程分支取回六个类和一个空模板。整合测试需要库存组的 `findExpiringLots`、主程序接线和两个界面的分享入口。已有同名改动时，先在 GitHub Desktop 对照后逐文件合入。

```powershell
$module = "ExpiryHeroAI/src/expiryhero"
$files = @("$module/AIHelper.java", "$module/AIServiceException.java", "$module/AIFeature.java",
    "$module/RecipeFeature.java", "$module/WasteAdviceFeature.java",
    "$module/ShareMessageFeature.java", "ExpiryHeroAI/config.example.txt")
git restore --source=feature/simple-course-version --worktree -- @files
```

确认文件无误后，在同一个 PowerShell 窗口按上述清单选择本模块文件。如果目标分支已跟踪上一版 `MealPlanner.java`，还要同步该文件的删除；可以先用 `git ls-files -- "$module/MealPlanner.java"` 查看是否存在已跟踪的旧版。

```powershell
git add -- @files
git diff --cached --name-only
git diff --cached --check
```

如果组长希望交接说明也随分支提交，再单独运行 `git add -- Yj_AI分支交接.md`。仓库根 `.gitignore` 由整合者维护；分支如尚无上述规则，先在该分支的根 .gitignore 单独补上 config.txt 和 ai_log.txt 两行，再放入真实配置；用 git add -p -- .gitignore 单独暂存这两行供整合者审阅。合并后按上面的菜单测试重新验证入口与三项功能。
