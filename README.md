# ExpiryHero AI · WIX1002 course version

A four-person Java project for the Student Learning & Education track. A student records groceries, practises choosing which lot to use first, and sees the RM value of food eaten or discarded. The team links these decisions to **SDG 12, Responsible Consumption and Production**. [Competition](https://hackathon.ilmu.ai/competitions/3)

## Run in NetBeans

1. Open the inner **ExpiryHeroAI** folder containing `build.xml` and `nbproject`. Use JDK 17 or newer.
2. Press **F6**. The main class is `expiryhero.ConsoleApp`. Enter a number in NetBeans Output. **14 About** explains the track and SDG.
3. **13 Open GUI** hands this session to xw's Swing window. Both interfaces use the same application object. To return to the text interface, close the window and press F6 again.

Building the project creates `dist-course/ExpiryHeroAI.jar` inside the inner project folder. With JDK 17 installed, you can also run `java -jar path/to/ExpiryHeroAI.jar` from a terminal.

The files below live in the **working directory**. NetBeans normally uses the inner project folder. One folder represents one student's local kitchen. Run one copy at a time. The course version has its own flat text format. To test it alongside an older desktop build, give it a separate working directory.

## A short classroom demonstration

Add a Fresh lot of tofu, quantity 2, RM3.50 each, dated today. Add a second Packaged lot of bread with a later date. View the inventory and search for tofu. Start a challenge and choose a lot by its printed date. Request a recipe, record one tofu unit as eaten and the other as discarded, then export the weekly report. In an otherwise empty kitchen, the result is **RM3.50 used, RM3.50 discarded, and a 50.00% waste rate**. Restart and check the remaining bread, the report and the saved score.

- The quantity is a count of whole units defined consistently for that lot. The price is RM per unit. A correction edits or deletes a lot. An actual use or disposal records activity.
- The food type chooses the warning threshold. Fresh food warns from 2 days, packaged food from 3, and frozen food from 7. Today counts as 0. A passed printed date is marked **Past Date** and excluded from use and recipes. Storage tips support discussion. The student still checks the package and storage conditions.
- The report includes today and the six preceding calendar dates. Unit waste rate is discarded units divided by all eaten and discarded units. Value waste rate uses the corresponding RM amounts. A zero denominator displays **N/A**. Later price changes do not change an earlier movement.

## Configure ILMU for judging

Copy `ExpiryHeroAI/config.example.txt` to **config.txt** in the working directory. Set `API_KEY` locally. The optional `MODEL` must be available to that account. The default is `ilmu-mini-v3.3`. The app sends the prompt to the official chat-completions endpoint using HTTPS. The recipe sends near-expiry ingredient data. Waste advice sends the seven-day report. [ILMU quickstart](https://docs.ilmu.ai/docs/getting-started/quickstart.md)

For an offline demonstration, leave the key empty. The screen explains the connection or key problem, identifies the source as offline rules and continues the menu. With no eligible ingredient, the recipe feature explains why locally. To verify live access, choose **9 AI recipe** with a qualifying lot, or **10 AI waste advice**, then look for the **ILMU online** label and the matching log entry. Keep the real key on the judge's computer.

## Text formats

All project data is UTF-8. Dates use `YYYY-MM-DD`. Decimal money uses a full stop. The files are created as needed.

| File | Format |
| --- | --- |
| `config.txt` | One `NAME=value` setting per line. Example setting names are `API_KEY` and `MODEL`. Git ignores this local file. |
| `groceries.txt` | One action per line, oldest first. Fields are separated by a vertical bar. The table below gives the exact order. Names and categories cannot contain that separator or a line break. |
| `progress.txt` | One completed answer per line. `1` means correct and `0` means incorrect. Sum the ones and count the lines to recover the score. |
| `ai_log.txt` | Each entry starts with a local timestamp in brackets plus the answer source and feature name. The following lines hold the displayed answer. A blank line separates entries. Offline replies are labelled too. |
| `report.txt` | Human-readable report, with the ending date, eaten quantity/value, discarded quantity/value and both waste rates on labelled lines. Each export writes the current report over the previous one. |

| First field in groceries.txt | Fields, in order |
| --- | --- |
| A or E | action, lot ID, type, grocery name, category, quantity, printed date, unit price in RM |
| D | action, lot ID |
| U or W | action, action date, lot ID, grocery name at the time, quantity moved, unit price in RM at the time |

Example rows are `A|1|Fresh|Tofu|Protein|2|2026-12-10|3.50` and `U|2026-12-09|1|Tofu|1|3.50`. On restart the manager follows the rows in order. **U** means eaten and **W** means discarded. One movement supplies both the stock deduction and the report entry. Reaching zero removes the lot from the active array. This format supports 100 active lots.

## Team handoff

- [要求检查表](要求检查表.md) maps the assignment to files, methods and verification.
- [分工与讲解](分工与讲解.md) explains each person's code and provides viva practice questions.
- [Yj 的 feature-ai 文件清单](Yj_AI分支交接.md) separates Yj's files from the integration points the team shares.
