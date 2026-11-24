# ExpiryHeroAI
A Java-based smart food inventory and waste reduction application with AI-powered meal recommendations

## Run the team's AI suggestions

Open the inner `ExpiryHeroAI` folder (the one containing `build.xml`) in NetBeans. Use a Java platform that supports source level 26. Press **F6** to open the dashboard, then click **AI Suggestions**.

- **Recipe** uses up to three current inventory lots marked **Expiring Soon**, earliest first. Try it with the sample Milk, or add a food expiring today.
- **Waste advice** reads Li Shan's `waste.txt` from the project working directory. It reports on today and the previous six days. The waste rate is based on quantities. Only discarded food has a recorded price. An empty week is supported.
- **Share food** drafts a message for roommates or a community group and saves it to `share_list.txt`. The student can copy it from the result window. Drafting a message keeps the inventory quantity intact.

All three features work offline. To try ILMU, copy `config.example.txt` to `config.txt` beside `build.xml`, fill in `API_KEY=` in the local copy, and try the button again. A successful online answer shows **ILMU online**. The displayed answers are recorded in `ai_log.txt`. Keep the key and runtime files on your computer.
