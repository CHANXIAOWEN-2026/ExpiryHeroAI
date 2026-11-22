# ExpiryHero AI · WIX1002 course version

The only user role is **student**. Each student manages one kitchen, learns which grocery lot to use first, and sees how much food was eaten or discarded. The weekly report helps students reduce waste (**SDG 12 · Responsible Consumption and Production**). Students can offer surplus food to roommates or a community group so someone else can use it (**SDG 2 · Zero Hunger**). [Competition](https://hackathon.ilmu.ai/competitions/3)

## Team

**404 ERROR** · **Track 7 · Community & Social Impact** · **GroupNo（待定）**

| Member | Module |
| --- | --- |
| CHAN XIAO WEN (xw) | Team leader, console and Swing interfaces |
| ERICA KEOK JENG JENG (Erica) | Inventory |
| CHIN LI SHAN (ls) | Waste tracking and learning challenge |
| LIU YIJUN (Yj) | AI features |

## Run the client

1. In NetBeans, open the inner **ExpiryHeroAI** folder containing `build.xml` and `nbproject`. Select **JDK 17** as the project's Java Platform. The IDE itself may run on a newer JDK. If switching from the earlier course build, use **Clean and Build** once.
2. Press **F6** for the Scanner menu. Enter **14** for About, **11** for the challenge, or **0** to exit.
3. Enter **13** to open the Swing window with the current kitchen. Its Inventory tab operates on the same lots. Its Dashboard shows reports, AI suggestions and learning progress. Close the window and run again to return to the console.

NetBeans uses the standard build/ directory. Clean and Build produces `dist/ExpiryHeroAI.jar` in the inner folder. It can also be run using `java -jar path/to/ExpiryHeroAI.jar`. The working directory determines where the kitchen files live. In NetBeans this is normally the inner project folder. Use a separate empty folder for a fresh demonstration and run one copy per kitchen.

## A short classroom demonstration

1. With an empty inventory, choose **15 Load demo kitchen** or the Dashboard button of the same name. The app adds five lots dated relative to today: Spinach (yesterday), Tofu (tomorrow), Bread (in two days), Peas (in eight days) and Rice (in ten days). The menu now shows **Kitchen: 5 lots | 2 expiring soon | 1 past date**. An occupied inventory refuses the demo.
2. Choose **8** to export the weekly report. In a fresh working folder, the demo has used one tofu at RM 3.50 and discarded one spinach at RM 1.50. Waste is **50.00% by units** and **30.00% by value**. If the folder has earlier movements, the weekly report includes those too.
3. Choose **11** and compare the dates. Tofu is the correct choice. The feedback includes **Storage tip (Fresh)** and the saved score. A wrong answer also shows the correct lot's storage tip. Choose **9** for a recipe or **10** for three waste suggestions.
4. Choose **16 Share food with community**. Choose **1** for roommates or **2** for a community group. **0** cancels. The app prepares a draft with up to three in-date lots in their warning windows. The draft asks the recipient to check condition and storage. The student can copy it and arrange collection separately. Generating a draft leaves quantities as they are.
5. Choose **13** to use, edit or discard a lot in the GUI. Restart to see the saved quantities and quiz score.

- One lot uses whole units and one purchase price per unit. Editing or deleting a mistaken entry is a correction. Recording use or waste logs the actual quantity.
- Today counts as zero days left. The **Status** column shows **Past Date** after the printed date, **Expiring Soon** from day zero through the warning threshold, and **OK** for a later date. The thresholds are two days for Fresh, three for Packaged and seven for Frozen. In menu **3**, try `OK` to find a date status or `Fresh` to find a food type. Past-date lots stay visible and can be discarded. Recipes and the use action require an in-date lot. The student also checks its condition and the package's storage instructions.
- Quantities appear as **1 unit**, **2 units** or **0 units**. The console list, GUI table and movement prompts, recipes and weekly report all use `GroceryItem.unitsText(long)`.
- A report covers today and the six preceding calendar dates. Unit waste rate is discarded units divided by all recorded units. Value waste rate uses RM amounts. A zero denominator displays **N/A**. Historical amounts use the price stored with each movement.

## Plain text files

All files use UTF-8. Dates are strings in `YYYY-MM-DD` format. The two tables on disk have **no header** and use one row per line. The vertical bar separates fields, so names and categories must fit on one line and cannot contain a vertical bar.

| File | What a row contains | When it changes |
| --- | --- | --- |
| `groceries.txt` | `id\|type\|name\|category\|quantity\|expiryDate\|price` | Each successful stock change rewrites the current inventory. Lots with zero units disappear. Startup reads one active lot per row. |
| `waste_log.txt` | `date\|id\|name\|USED or WASTED\|quantity\|price` | After the stock update, eating and discarding append a movement with the unit price at that time. The weekly report reads only this file. |
| `progress.txt` | A single `1` for a correct answer or `0` for an incorrect one | Each completed challenge appends one mark. The score counts marks on disk. |
| `ai_log.txt` | Local timestamp in square brackets, then source, feature name and the complete answer; a blank line ends the entry | All three AI features save the text before the screen displays it, including offline replies. |
| `share_list.txt` | `YYYY-MM-DD\|message` (split at the first vertical bar) | Menu 16 or the Dashboard appends one line for each completed sharing draft. An empty selection or a cancelled action creates no draft. |
| `report.txt` | Report ending date, used and discarded units and RM, followed by waste rates by units and by value | Menu 8 or the GUI Export report button overwrites the previous export. |
| `config.txt` | One `NAME=value` setting per line. Use `API_KEY` and optionally `MODEL`. | The evaluator edits this local file. Git ignores it. |

For example, this **current inventory** row represents one unit of tofu:

```text
1|Fresh|Tofu|Protein|1|2026-12-10|3.5
```

A **movement** looks like this:

```text
2026-12-09|1|Tofu|USED|1|3.5
```

The next ID is the highest **current** ID plus one, or 1 on an empty shelf. A former ID can be reused. Each movement keeps its own name and original price so reuse or editing cannot change an old report. The file preserves the entered numeric price, and the screen formats RM to two decimal places.

### If a stock change fails

The console and Swing show **Check your input** for invalid input and **File error** for a failed write. Adding, editing, deleting or recording food changes the in-memory inventory before writing `groceries.txt`. After a file error, the running app can still show the change. Check the file and restart to see what was saved before entering the movement again. If the stock was saved but appending to `waste_log.txt` failed, the error says the inventory was already updated.

For the group leader's six-argument milk example, use a separate test copy and declare `public static void main(String[] args) throws java.io.IOException`, or catch that exception around `inventory.addItem(milk)`. The fourth-round `addItem` reports write errors through this checked exception. The original example can stay in the team's reference material.

## Configure ILMU for judging

Copy the project's `config.example.txt` to **config.txt** in the working directory. Fill in a valid team `API_KEY`. The default model is `ilmu-mini-v3.3`; the optional `MODEL` setting selects a model available to that account. Menu **9** sends up to three eligible grocery lots; **10** sends the seven-day totals for three suggestions; **16** sends the eligible lots and the selected audience for an English sharing message. A successful reply is labelled **ILMU online**. [ILMU Quickstart](https://docs.ilmu.ai/docs/getting-started/quickstart.md)

For an offline demonstration, leave the key empty or omit the file. When an AI feature finds no key, the screen says **AI is offline (no API key in config.txt). Showing a local suggestion instead.** The feature explains connection failures and timeouts too. When there are no suitable ingredients, the recipe feature explains this inventory result locally.

## Package and run the submission

From the repository root run `.\打包提交.ps1 -GroupNo G05` in PowerShell with JDK 17 or later on PATH. Replace `G05` with the assigned group number. Defaults are `-TrackNo T7 -ProjectName ExpiryHeroAI`. The script builds sample data in a clean kitchen, creates `release/G05_T7_ExpiryHeroAI.zip` for that example, extracts it, compiles the extracted sources and runs the console to check the result.

After extraction, open the inner `ExpiryHeroAI` folder in NetBeans. For the packaged example, copy the five `sample-data/*.txt` files into an empty kitchen working directory before starting. Dates in that example reflect the packaging day. For new dates, start in an empty folder and select 15. To enable online AI, create your own local configuration from `config.example.txt`.

## Team documents

The links below open report assets in the team repository. The source ZIP includes the run instructions above and the sample kitchen files.

- [Report figures and checklist](报告素材/截图与检查表对照.md) links the actual GUI, console, saved-file and restart evidence to the template.
- [Code excerpts and file examples](报告素材/代码节选与数据示例.md) gives the source lines for the report.
- [Class diagram](报告素材/UML/ExpiryHeroAI.png) and [PlantUML source](报告素材/UML/ExpiryHeroAI.puml).

- [官方要求与评分对照](官方要求与评分对照.md) maps the published coursework and judging criteria to this project.
- [要求检查表](要求检查表.md) connects each competition requirement to source and a demonstration.
- [分工与讲解](分工与讲解.md) explains each member's methods and includes viva practice questions.
- [Yj 的 feature-ai 交接](Yj_AI分支交接.md) lists the AI files, shared interfaces and selective Git steps.
