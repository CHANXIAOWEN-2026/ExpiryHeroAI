# ExpiryHero AI · WIX1002 course version

A student manages one kitchen, learns which grocery lot to use first, and sees how much food was eaten or discarded. The inventory challenge supports the registered **Student Learning & Education** track. The weekly report connects students' food decisions with **SDG 12, Responsible Consumption and Production**. [Competition](https://hackathon.ilmu.ai/competitions/3)

## Run the client

1. In NetBeans, open the inner **ExpiryHeroAI** folder containing `build.xml` and `nbproject`. Use JDK 17 or newer. If switching from the earlier course build, use **Clean and Build** once.
2. Press **F6** for the Scanner menu. Enter **14** for About, **11** for the challenge, or **0** to exit.
3. Enter **13** to open the Swing window with the current kitchen. Its Inventory tab operates on the same lots. Its Dashboard shows reports, AI suggestions and learning progress. Close the window and run again to return to the console.

Clean and Build produces `dist-course/ExpiryHeroAI.jar` in the inner folder. It can also be run using `java -jar path/to/ExpiryHeroAI.jar`. The working directory determines where the kitchen files live. In NetBeans this is normally the inner project folder. Use a separate empty folder for a fresh demonstration and run one copy per kitchen.

## A short classroom demonstration

Add two units of fresh Tofu at RM 3.50 each, dated today. Add one packaged Bread with a later date. Start a challenge and explain which printed date comes first. Request a recipe. Record one tofu as eaten and one as discarded. Display the stock, export the weekly report, then restart. The bread is still on the shelf, the tofu has two movement rows, and the report shows **RM 3.50 used, RM 3.50 wasted and a 50.00% waste rate**. The learning score survives too.

- One lot uses whole units and one purchase price per unit. Editing or deleting a mistaken entry is a correction. Recording use or waste logs the actual quantity.
- Today counts as zero days left. Fresh food warns at two days, packaged at three and frozen at seven. Past-date lots stay visible and can be discarded. Recipes and the use action require an in-date lot. The student also checks its condition and the package's storage instructions.
- A report covers today and the six preceding calendar dates. Unit waste rate is discarded units divided by all recorded units. Value waste rate uses RM amounts. A zero denominator displays **N/A**. Historical amounts use the price stored with each movement.

## Plain text files

All files use UTF-8. Dates are strings in `YYYY-MM-DD` format. The two tables on disk have **no header** and use one row per line. The vertical bar separates fields, so names and categories must fit on one line and cannot contain a vertical bar.

| File | What a row contains | When it changes |
| --- | --- | --- |
| `groceries.txt` | `id\|type\|name\|category\|quantity\|expiryDate\|price` | Each successful stock change rewrites the current inventory. Lots with zero units disappear. Startup reads one active lot per row. |
| `waste_log.txt` | `date\|id\|name\|USED or WASTED\|quantity\|price` | Eating and discarding append a movement with the unit price at that time. The weekly report reads only this file. |
| `progress.txt` | A single `1` for a correct answer or `0` for an incorrect one | Each completed challenge appends one mark. The score counts marks on disk. |
| `ai_log.txt` | Local timestamp in square brackets, then source, feature name and the complete answer; a blank line ends the entry | Both AI features save the text before the screen displays it, including offline replies. |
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

**Using data from the first course version (`541008b`).** That version stored action rows in `groceries.txt`. Keep a copy of its whole kitchen and use a new folder for this version. To carry over an old kitchen manually, use the previous version's menu 2 to read the final stock and enter the seven fields per remaining lot in the new inventory file. In the old file, a U or W row stored the action, date, ID, name, quantity and price. Copy those movements to the new log in the order shown above, spelling the action USED or WASTED. The existing progress and AI logs keep their formats.

## Configure ILMU for judging

Copy the project's `config.example.txt` to **config.txt** in the working directory. Fill in a valid team `API_KEY`. The default model is `ilmu-mini-v3.3`; the optional `MODEL` setting selects a model available to that account. Menu **9** sends up to three eligible grocery lots; **10** sends the seven-day totals for three suggestions. A successful reply is labelled **ILMU online**. [ILMU Quickstart](https://docs.ilmu.ai/docs/getting-started/quickstart.md)

For an offline demonstration, leave the key empty or omit the file. When an AI feature finds no key, the screen says **AI is offline (no API key in config.txt). Showing a local suggestion instead.** The feature explains connection failures and timeouts too. When there are no suitable ingredients, the recipe feature explains this inventory result locally.

## Team documents

- [要求检查表](要求检查表.md) connects each competition requirement to source and a demonstration.
- [分工与讲解](分工与讲解.md) explains each member's methods and includes viva practice questions.
- [Yj 的 feature-ai 交接](Yj_AI分支交接.md) lists the AI files, shared interfaces and selective Git steps.
