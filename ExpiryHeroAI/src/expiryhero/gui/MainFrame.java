/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package expiryhero.gui;
/**
 *
 * @author 404 Error
 */
import expiryhero.model.FoodItem;
import expiryhero.exception.InvalidFoodException;
import expiryhero.model.InventoryManager;
import expiryhero.storage.InventoryFileManager;
import java.io.IOException;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;

public class MainFrame extends JFrame {
    private final InventoryManager inventory = new InventoryManager();
    private final InventoryFileManager storage = new InventoryFileManager();
    private boolean storageReady = false;
    private WasteTrackerPanel wastePanel;
    private boolean saveFailed;

    private FoodItem[] getFoods() {
        int count = inventory.getCount();
        FoodItem[] result = new FoodItem[count];
        for (int i = 0; i < count; i++) {
            result[i] = inventory.getFoodAt(i);
        }
        return result;
    }
    private final DashboardPanel dashboardPanel = new DashboardPanel();
    private final FoodFormPanel foodFormPanel = new FoodFormPanel();
    private final InventoryPanel inventoryPanel = new InventoryPanel();
    private final RightPanel rightPanel = new RightPanel();

    public MainFrame() {
        try { expiryhero.storage.StorageCoordinator.recover(); }
        catch (IOException ex) { throw new IllegalStateException("Cannot recover saved data. Keep the data folder intact.", ex); }
        setTitle("ExpiryHero AI | Smart Food Waste Management");
        setSize(1500, 900);
        setMinimumSize(new Dimension(1200, 750));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(Theme.BACKGROUND);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        setContentPane(mainPanel);

        JPanel workspace = new JPanel(new BorderLayout(0, 12));
        workspace.setOpaque(false);
        workspace.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 14));
        workspace.add(new HeaderPanel(), BorderLayout.NORTH);
        CardLayout cards = new CardLayout();
        JPanel pages = new JPanel(cards);
        pages.setBackground(Theme.BACKGROUND);
        pages.add(workspace, "inventory");
        wastePanel = new WasteTrackerPanel(inventory, this::refreshTable);
        pages.add(wastePanel, "waste");
        AISuggestionsPanel aiPanel = new AISuggestionsPanel(inventory, wastePanel);
        pages.add(aiPanel, "ai");
        CommunityImpactPanel impactPanel = new CommunityImpactPanel(wastePanel);
        pages.add(impactPanel, "impact");
        SettingsPanel settingsPanel = new SettingsPanel();
        pages.add(settingsPanel, "settings");
        mainPanel.add(pages, BorderLayout.CENTER);

        // Dashboard cards stretch across the workspace.
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(Theme.BACKGROUND);
        contentPanel.add(dashboardPanel, BorderLayout.NORTH);

        // Main workspace: food form + inventory on the left,
        // alerts, chart placeholder and tips on the right.
        JPanel lowerSection = new JPanel(new BorderLayout(15, 0));
        lowerSection.setBackground(Theme.BACKGROUND);

        JPanel leftColumn = new JPanel(new BorderLayout(15, 15));
        leftColumn.setBackground(Theme.BACKGROUND);
        leftColumn.add(foodFormPanel, BorderLayout.NORTH);
        leftColumn.add(inventoryPanel, BorderLayout.CENTER);
        lowerSection.add(leftColumn, BorderLayout.CENTER);

        rightPanel.setPreferredSize(new Dimension(320, 0));
        lowerSection.add(rightPanel, BorderLayout.EAST);

        contentPanel.add(lowerSection, BorderLayout.CENTER);
        workspace.add(contentPanel, BorderLayout.CENTER);

        SidebarPanel sidebar = new SidebarPanel(this, () -> { cards.show(pages, "inventory"); inventoryPanel.focusTable(); }, () -> { wastePanel.refresh(); cards.show(pages, "waste"); }, () -> { aiPanel.refresh(); cards.show(pages, "ai"); }, () -> { impactPanel.refresh(); cards.show(pages, "impact"); }, () -> cards.show(pages, "settings"));
        mainPanel.add(sidebar, BorderLayout.WEST);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        buttons.setBackground(Theme.BACKGROUND);
        JButton add = makeButton("Add Food", new Color(8, 125, 41));
JButton remove = makeButton("Remove Food", new Color(220, 41, 46));
JButton check = makeButton("Check Expiry", new Color(18, 91, 191));
        add.addActionListener(e -> addFood());
        remove.addActionListener(e -> removeFood());
        check.addActionListener(e -> checkExpiry());
        JButton update = makeButton("Update Quantity", new Color(128, 84, 179));
        update.addActionListener(e -> updateQuantity());
        JButton updateDate = makeButton("Update Expiry Date", new Color(0, 115, 125));
        updateDate.addActionListener(e -> updateExpiryDate());
        buttons.add(add);
        buttons.add(update);
        buttons.add(updateDate);
        buttons.add(remove);
        buttons.add(check);
        workspace.add(buttons, BorderLayout.SOUTH);
        for (JButton b : new JButton[]{add,update,updateDate,remove,check}) b.putClientProperty("inventory.action",true);
        Runnable translate = () -> { InventoryLanguage.set(settingsPanel.getLanguage()); InventoryLanguage.dialogDefaults(); InventoryLanguage.apply(sidebar); sidebar.refreshImpactLanguage(); impactPanel.refresh(); InventoryLanguage.apply(workspace); aiPanel.refreshLanguage(); inventoryPanel.refreshLanguage(); wastePanel.refreshLanguage(); wastePanel.refresh(); rightPanel.updateAlerts(getFoods()); rightPanel.updateChart(getFoods()); rightPanel.updateTips(getFoods()); workspace.revalidate(); workspace.repaint(); sidebar.revalidate(); sidebar.repaint(); };
        settingsPanel.onReset(() -> {boolean ok=resetRecords(aiPanel);if(ok)impactPanel.refresh();return ok;});
        settingsPanel.onBackup(() -> manageBackup(aiPanel,false,impactPanel));
        settingsPanel.onRestore(() -> manageBackup(aiPanel,true,impactPanel));
        settingsPanel.onLanguageChange(translate);
        settingsPanel.allowExpiryChange(aiPanel::isIdle);
        settingsPanel.onExpiryChange(() -> {
            refreshDisplays();
            aiPanel.resetResponse();
            aiPanel.refresh();
            wastePanel.refresh();
        });
        translate.run();

        if (!wastePanel.isHistoryReady()) throw new IllegalStateException("Cannot load waste history. Original files preserved.");
        loadInventory();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent e) {
                if (saveFailed) refreshTable();
                if (!saveFailed) dispose();
            }
        });
    }

    
    private JButton makeButton(String text, Color color) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

                // Rounded background
                Color fill = color;

                if (getModel().isPressed()) {
                    fill = color.darker();
                } else if (getModel().isRollover()) {
                    fill = color.brighter();
                }

                g2.setColor(fill);
                g2.fillRoundRect(
                    0, 0, getWidth(), getHeight(), 24, 24);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setMargin(new Insets(0, 8, 0, 8));
        button.setPreferredSize(new Dimension(button.getFontMetrics(button.getFont()).stringWidth(text) + 64, 44));
        button.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // White button icons
        button.setIcon(new Icon() {

            @Override
            public int getIconWidth() {
                return 22;
            }

            @Override
            public int getIconHeight() {
                return 22;
            }

            @Override
            public void paintIcon(Component c, Graphics g,
                                  int x, int y) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.translate(x, y);

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(Color.WHITE);

                g2.setStroke(new BasicStroke(
                    2f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));

                switch (text) {

                    case "Add Food":
                        // Plus icon
                        g2.drawLine(11, 4, 11, 18);
                        g2.drawLine(4, 11, 18, 11);
                        break;

                    case "Update Quantity":
                        g2.drawLine(5, 17, 17, 5);
                        g2.drawLine(5, 17, 5, 12);
                        g2.drawLine(5, 17, 10, 17);
                        g2.drawLine(14, 4, 18, 8);
                        break;

                    case "Remove Food":
                        // Trash bin icon
                        g2.drawRoundRect(5, 6, 12, 14, 2, 2);
                        g2.drawLine(3, 5, 19, 5);
                        g2.drawLine(8, 2, 14, 2);
                        g2.drawLine(9, 9, 9, 17);
                        g2.drawLine(13, 9, 13, 17);
                        break;

                    case "Update Expiry Date":
                    case "Check Expiry":
                        // Calendar icon
                        g2.drawRoundRect(2, 4, 18, 16, 3, 3);
                        g2.drawLine(2, 9, 20, 9);
                        g2.drawLine(7, 2, 7, 6);
                        g2.drawLine(15, 2, 15, 6);
                        g2.fillOval(7, 12, 2, 2);
                        g2.fillOval(13, 12, 2, 2);
                        break;
                }

                g2.dispose();
            }
        });

        button.setIconTextGap(10);

        return button;
    }


    private void loadInventory() {
        try {
            storage.load(inventory);
            storageReady = true;
            refreshTable();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, InventoryLanguage.t("Cannot load inventory. The original file will not be overwritten.") + "\n" + storage.getFile() + "\n" + ex.getMessage(), InventoryLanguage.t("Storage error"), JOptionPane.ERROR_MESSAGE);
            throw new IllegalStateException("Cannot load inventory", ex);
        }
    }

    private void manageBackup(AISuggestionsPanel ai,boolean restore,CommunityImpactPanel impact){
        if(!ai.isIdle()){JOptionPane.showMessageDialog(this,InventoryLanguage.pick("Wait for AI generation to finish.","Tunggu penjanaan AI selesai.","请等待 AI 生成完成。","AI உருவாக்கம் முடியும் வரை காத்திருக்கவும்."));return;}
        JFileChooser chooser=new JFileChooser();chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("ZIP (*.zip)","zip"));
        if(!restore)chooser.setSelectedFile(new java.io.File("ExpiryHero-"+java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"))+".zip"));
        if((restore?chooser.showOpenDialog(this):chooser.showSaveDialog(this))!=JFileChooser.APPROVE_OPTION)return;
        java.nio.file.Path target=chooser.getSelectedFile().toPath();if(!restore&&!target.toString().toLowerCase(java.util.Locale.ROOT).endsWith(".zip"))target=java.nio.file.Paths.get(target+".zip");
        java.nio.file.Path stage=null;boolean committing=false;
        try{
            if(restore){stage=expiryhero.storage.StorageCoordinator.stage();expiryhero.storage.RecordBackup.validateAndStage(target,stage);
                if(JOptionPane.showConfirmDialog(this,InventoryLanguage.pick("Replace current records? A safety backup will be created.","Gantikan rekod semasa? Sandaran akan dibuat.","替换当前记录？将创建安全备份。","தற்போதைய பதிவுகளை மாற்றவா? காப்புப்பிரதி உருவாக்கப்படும்."),"ExpiryHero AI",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;}
            refreshTable();if(saveFailed)return;
            if(restore){expiryhero.storage.StorageCoordinator.protectedBackup();committing=true;expiryhero.storage.StorageCoordinator.commit(stage);
                while(inventory.getCount()>0){FoodItem f=inventory.getFoodAt(0);inventory.deleteFood(f.getName(),f.getExpiryDate());}storage.load(inventory);wastePanel.reloadRecords();if(!wastePanel.isHistoryReady())throw new IOException("History reload failed");refreshDisplays();ai.resetResponse();ai.refresh();impact.refresh();committing=false;
            }else expiryhero.storage.RecordBackup.exportTo(target);
            JOptionPane.showMessageDialog(this,InventoryLanguage.pick("Operation completed.","Operasi selesai.","操作完成。","செயல் முடிந்தது."));
        }catch(Exception ex){JOptionPane.showMessageDialog(this,InventoryLanguage.pick("Data operation failed.","Operasi data gagal.","数据操作失败。","தரவு செயல் தோல்வி.")+"\n"+ex.getMessage());if(committing){storageReady=false;dispose();System.exit(1);}}
        finally{expiryhero.storage.StorageCoordinator.cleanup(stage);}
    }

    private boolean resetRecords(AISuggestionsPanel aiPanel) {
        if (!aiPanel.isIdle()) { JOptionPane.showMessageDialog(this, InventoryLanguage.pick("Wait for AI generation to finish.","Tunggu penjanaan AI selesai.","请等待 AI 生成完成。","AI உருவாக்கம் முடியும் வரை காத்திருக்கவும்.")); return false; }
        java.nio.file.Path stage=null;
        try {
            refreshTable(); if(saveFailed)return false;
            expiryhero.storage.StorageCoordinator.protectedBackup();
            stage=expiryhero.storage.StorageCoordinator.stage();
            new InventoryFileManager(stage.resolve("inventory.txt")).save(new InventoryManager());
            waste.FileManager.saveHistory(new waste.WasteTracker(),new waste.BatchDates(),stage.resolve("waste_history.txt"));
            expiryhero.storage.StorageCoordinator.commit(stage);
        } catch(Exception ex) {
            JOptionPane.showMessageDialog(this,InventoryLanguage.pick("Reset failed. Records were not cleared in memory. Backup may exist.","Tetapan semula gagal.","重置失败。内存记录未清空。","மீட்டமைப்பு தோல்வியடைந்தது.")+"\n"+ex.getMessage());return false;
        } finally {expiryhero.storage.StorageCoordinator.cleanup(stage);}
        while(inventory.getCount()>0){FoodItem f=inventory.getFoodAt(0);inventory.deleteFood(f.getName(),f.getExpiryDate());}
        wastePanel.clearRecords(); aiPanel.resetResponse(); refreshTable(); wastePanel.refresh(); aiPanel.refresh(); return true;
    }

    private void refreshTable() {
        if (storageReady) {
            java.nio.file.Path stage = null;
            try {
                stage = expiryhero.storage.StorageCoordinator.stage();
                new InventoryFileManager(stage.resolve("inventory.txt")).save(inventory);
                wastePanel.writeHistory(stage.resolve("waste_history.txt"));
                expiryhero.storage.StorageCoordinator.commit(stage);
                saveFailed = false;
            } catch (IOException | waste.DataFileException ex) {
                saveFailed = true;
                JOptionPane.showMessageDialog(this, InventoryLanguage.t("Save incomplete. Keep the application open and retry using Check Expiry.") + "\n" + ex.getMessage(), InventoryLanguage.t("Storage error"), JOptionPane.ERROR_MESSAGE);
            } finally { expiryhero.storage.StorageCoordinator.cleanup(stage); }
        }
        refreshDisplays();
    }

    private void refreshDisplays() {
        FoodItem[] foods = getFoods();
        inventoryPanel.showFoods(foods);
        int fresh = 0, soon = 0, expired = 0;
        for (FoodItem food : foods) {
            switch (food.getStatus()) {
                case "Expired": expired++; break;
                case "Expiring Soon": soon++; break;
                case "Fresh": fresh++; break;
            }
        }
        dashboardPanel.updateCounts(foods.length, fresh, soon, expired);
        rightPanel.updateAlerts(foods);
        rightPanel.updateChart(foods);
        rightPanel.updateTips(foods);
    }

    private void addFood() {
        try {
            String name = foodFormPanel.getFoodName();
            if (name.isEmpty()) {
                throw new InvalidFoodException(InventoryLanguage.t("Food name cannot be empty."));
            }
            int quantity = Integer.parseInt(foodFormPanel.getQuantityText());
            if (quantity <= 0) {
                throw new InvalidFoodException(InventoryLanguage.t("Quantity must be greater than zero."));
            }
            LocalDate expiryDate = LocalDate.parse(foodFormPanel.getExpiryText());
            FoodItem existing = inventory.searchFood(name, expiryDate);
            if (existing != null && (long) existing.getQuantity() + quantity > Integer.MAX_VALUE) {
                throw new InvalidFoodException(InventoryLanguage.t("Quantity is too large."));
            }
            if (!inventory.addFood(new FoodItem(name, quantity, expiryDate))) {
                JOptionPane.showMessageDialog(this, InventoryLanguage.t("Inventory is full (100 records)."));
                return;
            }
            refreshTable();
            foodFormPanel.clearFields();
            JOptionPane.showMessageDialog(this, InventoryLanguage.t("Food added successfully!"));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    InventoryLanguage.t("Please enter a valid whole number for quantity."));
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this,
                    InventoryLanguage.t("Please use YYYY-MM-DD for expiry date."));
        } catch (InvalidFoodException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void removeFood() {
        int row = inventoryPanel.getSelectedModelRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, InventoryLanguage.t("Please select a food item to remove."));
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                InventoryLanguage.t("Are you sure you want to remove this food?"),
                InventoryLanguage.t("Confirm Removal"), JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        FoodItem selected = inventory.getFoodAt(row);
        if (selected == null || !inventory.deleteFood(selected.getName(), selected.getExpiryDate())) return;
        refreshTable();
        JOptionPane.showMessageDialog(this, InventoryLanguage.t("Food removed successfully!"));
    }

    private void updateQuantity() {
        FoodItem selected = inventory.getFoodAt(inventoryPanel.getSelectedModelRow());
        if (selected == null) {
            JOptionPane.showMessageDialog(this, InventoryLanguage.t("Please select a food item first."));
            return;
        }
        String input = JOptionPane.showInputDialog(this,
                InventoryLanguage.t("Enter new quantity for ") + selected.getName(), selected.getQuantity());
        if (input == null) return;
        try {
            int quantity = Integer.parseInt(input.trim());
            if (quantity <= 0) throw new NumberFormatException();
            if (inventory.updateQuantity(selected.getName(), selected.getExpiryDate(), quantity)) {
                refreshTable();
                JOptionPane.showMessageDialog(this, InventoryLanguage.t("Quantity updated successfully!"));
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, InventoryLanguage.t("Enter a positive whole number."));
        }
    }

    private void updateExpiryDate() {
        FoodItem selected = inventory.getFoodAt(inventoryPanel.getSelectedModelRow());
        if (selected == null) {
            JOptionPane.showMessageDialog(this, InventoryLanguage.t("Please select a food item first."));
            return;
        }
        LocalDate oldDate = selected.getExpiryDate();
        JTextField dateField = new JTextField(oldDate.toString(), 12);
        JButton calendar = new JButton(InventoryLanguage.t("Choose Date"));
        calendar.addActionListener(e -> showExpiryCalendar(calendar, dateField));
        JPanel input = new JPanel(new BorderLayout(8, 8));
        input.add(new JLabel(InventoryLanguage.t("New expiry date (YYYY-MM-DD)")), BorderLayout.NORTH);
        input.add(dateField, BorderLayout.CENTER);
        input.add(calendar, BorderLayout.EAST);
        JPanel form = new JPanel(new BorderLayout(0, 10));
        form.add(new JLabel(selected.getName() + " | " + InventoryLanguage.t("Quantity") + ": " + selected.getQuantity()
                + " | " + InventoryLanguage.t("Current expiry: ") + oldDate), BorderLayout.NORTH);
        form.add(input, BorderLayout.CENTER);
        form.add(new JLabel(InventoryLanguage.t("Correct the recorded date using the food label.")), BorderLayout.SOUTH);
        InventoryLanguage.apply(form);
        while (JOptionPane.showConfirmDialog(this, form, InventoryLanguage.t("Update Expiry Date"),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            LocalDate newDate;
            try { newDate = LocalDate.parse(dateField.getText().trim()); }
            catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, InventoryLanguage.t("Enter a valid date in YYYY-MM-DD format."));
                continue;
            }
            if (newDate.equals(oldDate)) return;
            FoodItem target = inventory.searchFood(selected.getName(), newDate);
            if (target != null && JOptionPane.showConfirmDialog(this,
                    InventoryLanguage.t("A batch with this date already exists. Merge the quantities?"),
                    InventoryLanguage.t("Merge batches"), JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            if (!inventory.updateExpiryDate(selected.getName(), oldDate, newDate, target != null)) {
                JOptionPane.showMessageDialog(this, InventoryLanguage.t("Update failed. Check the batch and total quantity."));
                return;
            }
            refreshTable();
            JOptionPane.showMessageDialog(this, InventoryLanguage.t("Expiry date updated successfully!"));
            return;
        }
    }

    private void showExpiryCalendar(JButton anchor, JTextField dateField) {
        LocalDate initial;
        try {
            initial = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException ex) {
            initial = LocalDate.now();
        }
        JPopupMenu popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        popup.add(content);
        java.time.YearMonth[] displayed = {java.time.YearMonth.from(initial)};
        Runnable[] redraw = new Runnable[1];
        redraw[0] = () -> {
            content.removeAll();
            JPanel navigation = new JPanel(new BorderLayout());
            navigation.setOpaque(false);
            JButton previous = new JButton("<");
            JButton next = new JButton(">");
            JLabel monthTitle = new JLabel(
                    displayed[0].getMonth().toString() + " " + displayed[0].getYear(),
                    SwingConstants.CENTER);
            monthTitle.setFont(Theme.HEADING_FONT);
            previous.addActionListener(e -> {
                displayed[0] = displayed[0].minusMonths(1);
                redraw[0].run();
            });
            next.addActionListener(e -> {
                displayed[0] = displayed[0].plusMonths(1);
                redraw[0].run();
            });
            navigation.add(previous, BorderLayout.WEST);
            navigation.add(monthTitle, BorderLayout.CENTER);
            navigation.add(next, BorderLayout.EAST);
            content.add(navigation, BorderLayout.NORTH);
            JPanel days = new JPanel(new GridLayout(0, 7, 3, 3));
            days.setOpaque(false);
            for (String dayName : new String[]{"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"}) {
                JLabel header = new JLabel(dayName, SwingConstants.CENTER);
                header.setFont(new Font("Segoe UI", Font.BOLD, 11));
                days.add(header);
            }
            int blanks = displayed[0].atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < blanks; i++) days.add(new JLabel(""));
            for (int day = 1; day <= displayed[0].lengthOfMonth(); day++) {
                LocalDate date = displayed[0].atDay(day);
                JButton dayButton = new JButton(Integer.toString(day));
                dayButton.setMargin(new Insets(3, 3, 3, 3));
                dayButton.setPreferredSize(new Dimension(36, 32));
                dayButton.setFocusPainted(false);
                if (date.equals(LocalDate.now())) dayButton.setBackground(Theme.LIGHT_GREEN);
                dayButton.addActionListener(e -> {
                    dateField.setText(date.toString());
                    popup.setVisible(false);
                });
                days.add(dayButton);
            }
            content.add(days, BorderLayout.CENTER);
            content.revalidate();
            content.repaint();
            popup.pack();
        };
        redraw[0].run();
        popup.show(anchor, 0, anchor.getHeight());
    }

    private void checkExpiry() {
        refreshTable();
        FoodItem[] foods = getFoods();
        int fresh = 0, soon = 0, expired = 0;
        for (FoodItem food : foods) {
            switch (food.getStatus()) {
                case "Expired": expired++; break;
                case "Expiring Soon": soon++; break;
                default: fresh++; break;
            }
        }
        JOptionPane.showMessageDialog(this,
                InventoryLanguage.t("Expiry Check Results") + "\n\n" + InventoryLanguage.t("Expired") + ": " + expired
                + "\n" + InventoryLanguage.t("Expiring Soon") + ": " + soon + "\n" + InventoryLanguage.t("Fresh") + ": " + fresh);
    }
}
