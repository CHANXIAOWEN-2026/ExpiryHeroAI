package expiryhero.gui;
import java.awt.*;
import java.util.Objects;
import expiryheroai.RecipeArrays.Pairs;
import javax.swing.*;
final class InventoryLanguage {
    private static int index=0;
    private static final Pairs<String,String[]> map=new Pairs<>();
    static {
        map.put("Save incomplete. Keep the application open and retry using Check Expiry.", new String[]{"Save incomplete. Keep the application open and retry using Check Expiry.","Simpanan belum lengkap. Biarkan aplikasi terbuka dan cuba Semak Tarikh Luput.","保存未完成。请保持应用打开并使用检查有效期重试。","சேமிப்பு முழுமையடையவில்லை. செயலியைத் திறந்துவைத்து மீண்டும் காலாவதியைச் சரிபார்க்கவும்."});
        map.put("Cannot load inventory. The original file will not be overwritten.", new String[]{"Cannot load inventory. The original file will not be overwritten.","Inventori tidak dapat dimuatkan. Fail asal tidak akan ditulis ganti.","无法加载库存。原文件不会被覆盖。","இருப்பை ஏற்ற முடியவில்லை. அசல் கோப்பு மேலெழுதப்படாது."});
        map.put("Storage error", new String[]{"Storage error","Ralat storan","存储错误","சேமிப்பகப் பிழை"});
        map.put("Expiry Check Results", new String[]{"Expiry Check Results","Keputusan Semakan Luput","有效期检查结果","காலாவதி சரிபார்ப்பு முடிவுகள்"});
        map.put("Expiry date updated successfully!", new String[]{"Expiry date updated successfully!","Tarikh luput berjaya dikemas kini!","有效期已成功更新！","காலாவதி தேதி வெற்றிகரமாக புதுப்பிக்கப்பட்டது!"});
        map.put("Update failed. Check the batch and total quantity.", new String[]{"Update failed. Check the batch and total quantity.","Kemas kini gagal. Semak kelompok dan jumlah kuantiti.","更新失败。请检查批次和总数量。","புதுப்பிப்பு தோல்வி. தொகுதியையும் மொத்த அளவையும் சரிபார்க்கவும்."});
        map.put("Merge batches", new String[]{"Merge batches","Gabungkan kelompok","合并批次","தொகுதிகளை இணை"});
        map.put("A batch with this date already exists. Merge the quantities?", new String[]{"A batch with this date already exists. Merge the quantities?","Kelompok dengan tarikh ini sudah wujud. Gabungkan kuantiti?","此日期的批次已存在。是否合并数量？","இந்த தேதியுடன் ஒரு தொகுதி உள்ளது. அளவுகளை இணைக்கவா?"});
        map.put("Enter a valid date in YYYY-MM-DD format.", new String[]{"Enter a valid date in YYYY-MM-DD format.","Masukkan tarikh sah dalam format YYYY-MM-DD.","请输入 YYYY-MM-DD 格式的有效日期。","YYYY-MM-DD வடிவத்தில் சரியான தேதியை உள்ளிடவும்."});
        map.put("Correct the recorded date using the food label.", new String[]{"Correct the recorded date using the food label.","Betulkan tarikh berdasarkan label makanan.","请根据食品标签更正日期。","உணவு லேபிளைப் பயன்படுத்தி தேதியைத் திருத்தவும்."});
        map.put("Current expiry: ", new String[]{"Current expiry: ","Tarikh luput semasa: ","当前有效期：","தற்போதைய காலாவதி தேதி: "});
        map.put("New expiry date (YYYY-MM-DD)", new String[]{"New expiry date (YYYY-MM-DD)","Tarikh luput baharu (YYYY-MM-DD)","新有效期（YYYY-MM-DD）","புதிய காலாவதி தேதி (YYYY-MM-DD)"});
        map.put("Enter a positive whole number.", new String[]{"Enter a positive whole number.","Masukkan nombor bulat positif.","请输入正整数。","நேர்மறை முழு எண்ணை உள்ளிடவும்."});
        map.put("Quantity updated successfully!", new String[]{"Quantity updated successfully!","Kuantiti berjaya dikemas kini!","数量已成功更新！","அளவு வெற்றிகரமாக புதுப்பிக்கப்பட்டது!"});
        map.put("Enter new quantity for ", new String[]{"Enter new quantity for ","Masukkan kuantiti baharu untuk ","请输入新数量：","புதிய அளவை உள்ளிடவும்: "});
        map.put("Please use YYYY-MM-DD for expiry date.", new String[]{"Please use YYYY-MM-DD for expiry date.","Sila gunakan YYYY-MM-DD untuk tarikh luput.","有效期请使用 YYYY-MM-DD 格式。","காலாவதி தேதிக்கு YYYY-MM-DD வடிவத்தைப் பயன்படுத்தவும்."});
        map.put("Please enter a valid whole number for quantity.", new String[]{"Please enter a valid whole number for quantity.","Sila masukkan nombor bulat yang sah untuk kuantiti.","请输入有效的整数数量。","அளவுக்கு சரியான முழு எண்ணை உள்ளிடவும்."});
        map.put("Inventory is full (100 records).", new String[]{"Inventory is full (100 records).","Inventori penuh (100 rekod).","库存已满（100 条记录）。","இருப்பு நிரம்பியுள்ளது (100 பதிவுகள்)."});
        map.put("Quantity is too large.", new String[]{"Quantity is too large.","Kuantiti terlalu besar.","数量过大。","அளவு மிக அதிகம்."});
        map.put("Quantity must be greater than zero.", new String[]{"Quantity must be greater than zero.","Kuantiti mesti melebihi sifar.","数量必须大于零。","அளவு பூஜ்ஜியத்தை விட அதிகமாக இருக்க வேண்டும்."});
        map.put("Food name cannot be empty.", new String[]{"Food name cannot be empty.","Nama makanan tidak boleh kosong.","食物名称不能为空。","உணவின் பெயர் காலியாக இருக்கக்கூடாது."});
        map.put("Food added successfully!", new String[]{"Food added successfully!","Makanan berjaya ditambah!","食物已成功添加！","உணவு வெற்றிகரமாக சேர்க்கப்பட்டது!"});
        map.put("Please select a food item first.", new String[]{"Please select a food item first.","Sila pilih makanan dahulu.","请先选择食物。","முதலில் உணவைத் தேர்ந்தெடுக்கவும்."});
        map.put("Please select a food item to remove.", new String[]{"Please select a food item to remove.","Sila pilih makanan untuk dibuang.","请选择要删除的食物。","நீக்க வேண்டிய உணவைத் தேர்ந்தெடுக்கவும்."});
        map.put("Food removed successfully!", new String[]{"Food removed successfully!","Makanan berjaya dibuang!","食物已成功删除！","உணவு வெற்றிகரமாக நீக்கப்பட்டது!"});
        map.put("Confirm Removal", new String[]{"Confirm Removal","Sahkan Pembuangan","确认删除","நீக்கத்தை உறுதிசெய்"});
        map.put("Are you sure you want to remove this food?", new String[]{"Are you sure you want to remove this food?","Adakah anda pasti mahu membuang makanan ini?","您确定要删除此食物吗？","இந்த உணவை நீக்க விரும்புகிறீர்களா?"});
        map.put("Inventory", new String[]{"Inventory","Inventori","食物库存","உணவு இருப்பு"});
        map.put("Waste Tracker", new String[]{"Waste Tracker","Penjejak Pembaziran","浪费追踪","வீணாக்கக் கண்காணிப்பு"});
        map.put("AI Suggestions", new String[]{"AI Suggestions","Cadangan AI","AI 建议","AI பரிந்துரைகள்"});
        map.put("Settings", new String[]{"Settings","Tetapan","设置","அமைப்புகள்"});
        map.put("Total Food", new String[]{"Total Food","Jumlah Makanan","食物总数","மொத்த உணவு"});
        map.put("Fresh", new String[]{"Fresh","Segar","新鲜","புதியது"});
        map.put("Expiring Soon", new String[]{"Expiring Soon","Hampir Luput","即将过期","விரைவில் காலாவதியாகும்"});
        map.put("Expired", new String[]{"Expired","Tamat Tempoh","已过期","காலாவதியானது"});
        map.put("Food Inventory", new String[]{"Food Inventory","Inventori Makanan","食物库存","உணவு இருப்பு"});
        map.put("Food Name", new String[]{"Food Name","Nama Makanan","食物名称","உணவின் பெயர்"});
        map.put("Quantity", new String[]{"Quantity","Kuantiti","数量","அளவு"});
        map.put("Expiry Date", new String[]{"Expiry Date","Tarikh Luput","到期日期","காலாவதி தேதி"});
        map.put("Status", new String[]{"Status","Status","状态","நிலை"});
        map.put("Days Left", new String[]{"Days Left","Baki Hari","剩余天数","மீதமுள்ள நாட்கள்"});
        map.put("All Status", new String[]{"All Status","Semua Status","全部状态","அனைத்து நிலைகள்"});
        map.put("Search:", new String[]{"Search:","Cari:","搜索：","தேடல்:"});
        map.put("Add Food", new String[]{"Add Food","Tambah Makanan","添加食物","உணவைச் சேர்க்கவும்"});
        map.put("Update Quantity", new String[]{"Update Quantity","Kemas Kini Kuantiti","更新数量","அளவைப் புதுப்பிக்கவும்"});
        map.put("Update Expiry Date", new String[]{"Update Expiry Date","Kemas Kini Tarikh Luput","更新到期日期","தேதியைப் புதுப்பிக்கவும்"});
        map.put("Remove Food", new String[]{"Remove Food","Buang Makanan","移除食物","உணவை நீக்கவும்"});
        map.put("Check Expiry", new String[]{"Check Expiry","Semak Tarikh Luput","检查有效期","காலாவதியைச் சரிபார்"});
        map.put("Add New Food", new String[]{"Add New Food","Tambah Makanan Baharu","添加新食物","புதிய உணவைச் சேர்க்கவும்"});
        map.put("Choose Date", new String[]{"Choose Date","Pilih Tarikh","选择日期","தேதியைத் தேர்ந்தெடு"});
        map.put("Track your groceries and reduce food waste.", new String[]{"Track your groceries and reduce food waste.","Jejaki barangan dapur dan kurangkan pembaziran.","追踪食品并减少浪费。","உணவைக் கண்காணித்து வீணாவதைக் குறைக்கவும்."});
        map.put("e.g. Milk, Bread, Apples", new String[]{"e.g. Milk, Bread, Apples","cth. Susu, Roti, Epal","例如牛奶、面包、苹果","எ.கா. பால், ரொட்டி, ஆப்பிள்"});
        map.put("Number of items", new String[]{"Number of items","Bilangan item","物品数量","பொருட்களின் எண்ணிக்கை"});
        map.put("Type YYYY-MM-DD or use calendar", new String[]{"Type YYYY-MM-DD or use calendar","Taip YYYY-MM-DD atau guna kalendar","输入日期或使用日历","தேதியை உள்ளிடவும் அல்லது நாட்காட்டியைப் பயன்படுத்தவும்"});
        map.put("Expiry Alerts", new String[]{"Expiry Alerts","Amaran Luput","到期提醒","காலாவதி எச்சரிக்கைகள்"});
        map.put("Food Status Overview", new String[]{"Food Status Overview","Ringkasan Status Makanan","食物状态概览","உணவு நிலை சுருக்கம்"});
        map.put("AI Food-Saving Tip", new String[]{"AI Food-Saving Tip","Petua Penjimatan Makanan AI","AI 节约食物提示","AI உணவு சேமிப்பு குறிப்பு"});
        map.put("< Previous", new String[]{"< Previous","< Sebelum","< 上一个","< முந்தையது"});
        map.put("Next >", new String[]{"Next >","Seterusnya >","下一个 >","அடுத்தது >"});
        map.put("Today", new String[]{"Today","Hari Ini","今天","இன்று"});
        map.put("1 day", new String[]{"1 day","1 hari","1 天","1 நாள்"});
        map.put("items in inventory", new String[]{"items in inventory","item dalam inventori","库存物品","இருப்பில் உள்ள பொருட்கள்"});
        map.put("item in inventory", new String[]{"item in inventory","item dalam inventori","库存物品","இருப்பில் உள்ள பொருள்"});
        map.put("Smart Food Waste Management", new String[]{"Smart Food Waste Management","Pengurusan Pembaziran Makanan Pintar","智能食物浪费管理","நுண்ணறிவு உணவு வீணாக்க மேலாண்மை"});
        map.put("Smart Food Waste", new String[]{"Smart Food Waste","Pembaziran Makanan","智能食物浪费","உணவு வீணாக்கம்"});
        map.put("Management", new String[]{"Management","Pengurusan","管理","மேலாண்மை"});
        map.put("Food Waste Tracker", new String[]{"Food Waste Tracker","Penjejak Pembaziran Makanan","食物浪费追踪","உணவு வீணாக்கக் கண்காணிப்பு"});
        map.put("Track food usage, reduce waste and save money.", new String[]{"Track food usage, reduce waste and save money.","Jejaki penggunaan makanan, kurangkan pembaziran dan jimat wang.","追踪食物使用，减少浪费并节省金钱。","உணவுப் பயன்பாட்டைக் கண்காணித்து வீணாவதைக் குறைத்து பணத்தைச் சேமிக்கவும்."});
        map.put("Food Consumed", new String[]{"Food Consumed","Makanan Dimakan","已食用食物","உட்கொண்ட உணவு"});
        map.put("Food Wasted", new String[]{"Food Wasted","Makanan Dibazirkan","已浪费食物","வீணான உணவு"});
        map.put("Waste Rate", new String[]{"Waste Rate","Kadar Pembaziran","浪费率","வீணாக்க விகிதம்"});
        map.put("Money Lost", new String[]{"Money Lost","Kerugian Wang","金钱损失","பண இழப்பு"});
        map.put("Units consumed", new String[]{"Units consumed","Unit dimakan","食用数量","உட்கொண்ட அளவு"});
        map.put("Units wasted", new String[]{"Units wasted","Unit dibazirkan","浪费数量","வீணான அளவு"});
        map.put("Of recorded usage", new String[]{"Of recorded usage","Daripada penggunaan direkod","占记录用量","பதிவு செய்த பயன்பாட்டில்"});
        map.put("Estimated loss", new String[]{"Estimated loss","Anggaran kerugian","预计损失","மதிப்பிடப்பட்ட இழப்பு"});
        map.put("Record Food Usage", new String[]{"Record Food Usage","Rekod Penggunaan Makanan","记录食物使用","உணவுப் பயன்பாட்டைப் பதிவு செய்"});
        map.put("Food batch", new String[]{"Food batch","Kelompok makanan","食物批次","உணவுத் தொகுதி"});
        map.put("Waste reason", new String[]{"Waste reason","Sebab pembaziran","浪费原因","வீணாக்கக் காரணம்"});
        map.put("Unit price (RM, waste only)", new String[]{"Unit price (RM, waste only)","Harga seunit (RM, sisa sahaja)","单价（RM，仅浪费）","அலகு விலை (RM, வீணானவை மட்டும்)"});
        map.put("+ Record Used", new String[]{"+ Record Used","+ Rekod Penggunaan","+ 记录食用","+ பயன்பாட்டைப் பதிவு செய்"});
        map.put("×  Record Waste", new String[]{"×  Record Waste","× Rekod Pembaziran","× 记录浪费","× வீணாக்கத்தைப் பதிவு செய்"});
        map.put("Usage & Waste History", new String[]{"Usage & Waste History","Sejarah Penggunaan dan Pembaziran","使用与浪费记录","பயன்பாடு மற்றும் வீணாக்க வரலாறு"});
        map.put("All Records", new String[]{"All Records","Semua Rekod","全部记录","அனைத்துப் பதிவுகள்"});
        map.put("Used", new String[]{"Used","Digunakan","已使用","பயன்படுத்தியது"});
        map.put("Wasted", new String[]{"Wasted","Dibazirkan","已浪费","வீணானது"});
        map.put("# Remove Record", new String[]{"# Remove Record","# Padam Rekod","# 删除记录","# பதிவை நீக்கு"});
        map.put("Date", new String[]{"Date","Tarikh","日期","தேதி"});
        map.put("Food", new String[]{"Food","Makanan","食物","உணவு"});
        map.put("Type", new String[]{"Type","Jenis","类型","வகை"});
        map.put("Reason", new String[]{"Reason","Sebab","原因","காரணம்"});
        map.put("Loss (RM)", new String[]{"Loss (RM)","Kerugian (RM)","损失 (RM)","இழப்பு (RM)"});
        map.put("Waste Analysis", new String[]{"Waste Analysis","Analisis Pembaziran","浪费分析","வீணாக்கப் பகுப்பாய்வு"});
        map.put("Most Wasted Food", new String[]{"Most Wasted Food","Makanan Paling Dibazirkan","浪费最多的食物","அதிகம் வீணான உணவு"});
        map.put("Waste Report", new String[]{"Waste Report","Laporan Pembaziran","浪费报告","வீணாக்க அறிக்கை"});
        map.put("View Waste Report", new String[]{"View Waste Report","Lihat Laporan","查看浪费报告","அறிக்கையைப் பார்"});
        map.put("Spoiled", new String[]{"Spoiled","Rosak","变质","கெட்டுப்போனது"});
        map.put("Leftover", new String[]{"Leftover","Lebihan","剩余","மீதமானது"});
        map.put("None", new String[]{"None","Tiada","无","இல்லை"});
        map.put("Available: ", new String[]{"Available: ","Tersedia: ","可用：","கிடைக்கும்: "});
        map.put("Waste history is unavailable.", new String[]{"Waste history is unavailable.","Sejarah pembaziran tidak tersedia.","浪费记录不可用。","வீணாக்க வரலாறு கிடைக்கவில்லை."});
        map.put("Select a record first.", new String[]{"Select a record first.","Pilih rekod dahulu.","请先选择记录。","முதலில் பதிவைத் தேர்ந்தெடுக்கவும்."});
        map.put("Original batch date is unavailable.", new String[]{"Original batch date is unavailable.","Tarikh kelompok asal tidak tersedia.","原批次日期不可用。","அசல் தொகுதி தேதி கிடைக்கவில்லை."});
        map.put("Undo record", new String[]{"Undo record","Buat asal rekod","撤销记录","பதிவை மீட்டமை"});
        map.put("Inventory quantity would be too large.", new String[]{"Inventory quantity would be too large.","Kuantiti inventori terlalu besar.","库存数量过大。","இருப்பு அளவு மிக அதிகம்."});
        map.put("Inventory is full. Record was not removed.", new String[]{"Inventory is full. Record was not removed.","Inventori penuh. Rekod tidak dipadam.","库存已满，记录未删除。","இருப்பு நிரம்பியுள்ளது. பதிவு நீக்கப்படவில்லை."});
        map.put("Select a food batch first.", new String[]{"Select a food batch first.","Pilih kelompok makanan dahulu.","请先选择食物批次。","முதலில் உணவுத் தொகுதியைத் தேர்ந்தெடுக்கவும்."});
        map.put("Quantity must be between 1 and available stock.", new String[]{"Quantity must be between 1 and available stock.","Kuantiti mesti antara 1 dan stok tersedia.","数量必须介于 1 和可用库存之间。","அளவு 1 முதல் கிடைக்கும் இருப்பு வரை இருக்க வேண்டும்."});
        map.put("Usage total is too large.", new String[]{"Usage total is too large.","Jumlah penggunaan terlalu besar.","使用总量过大。","மொத்த பயன்பாடு மிக அதிகம்."});
        map.put("Enter a valid non-negative unit price.", new String[]{"Enter a valid non-negative unit price.","Masukkan harga seunit bukan negatif yang sah.","请输入有效的非负单价。","செல்லுபடியாகும் எதிர்மறையற்ற விலையை உள்ளிடவும்."});
        map.put("Invalid food name.", new String[]{"Invalid food name.","Nama makanan tidak sah.","食物名称无效。","உணவின் பெயர் தவறானது."});
        map.put("Inventory update failed.", new String[]{"Inventory update failed.","Kemas kini inventori gagal.","库存更新失败。","இருப்பு புதுப்பிப்பு தோல்வியடைந்தது."});
        map.put("Waste recorded.", new String[]{"Waste recorded.","Pembaziran direkodkan.","已记录浪费。","வீணாக்கம் பதிவு செய்யப்பட்டது."});
        map.put("Consumption recorded.", new String[]{"Consumption recorded.","Penggunaan direkodkan.","已记录食用。","பயன்பாடு பதிவு செய்யப்பட்டது."});
        map.put("Cannot record", new String[]{"Cannot record","Tidak dapat merekod","无法记录","பதிவு செய்ய முடியவில்லை"});
        map.put("Records", new String[]{"Records","Rekod","记录","பதிவுகள்"});
        map.put("Used items", new String[]{"Used items","Item digunakan","使用数量","பயன்படுத்திய அளவு"});
        map.put("Wasted items", new String[]{"Wasted items","Item dibazirkan","浪费数量","வீணான அளவு"});
        map.put("Total waste cost", new String[]{"Total waste cost","Jumlah kos pembaziran","浪费总成本","மொத்த வீணாக்கச் செலவு"});
        map.put("Waste by reason", new String[]{"Waste by reason","Pembaziran mengikut sebab","按原因统计浪费","காரணப்படி வீணாக்கம்"});
    }
    static void set(String code){index=0;String[] codes={"en","ms","zh","ta"};for(int i=0;i<codes.length;i++)if(codes[i].equals(code))index=i;}
    static String pick(String en,String ms,String zh,String ta){return new String[]{en,ms,zh,ta}[index];}
    static void font(JComponent c,String text){Font f=c.getFont();c.setFont(Theme.displayFont(text,f.getStyle(),f.getSize()));}
    static String t(String s){if(s==null)return null;if(s.matches("[0-9]+ days?")){String n=s.split(" ")[0];return pick(s,n+" hari",n+" 天",n+" நாட்கள்");}String[] a=map.get(s);return a==null?s:a[index];}
    static void dialogDefaults(){
        UIManager.put("OptionPane.messageDialogTitle",pick("Message","Mesej","消息","செய்தி"));
        UIManager.put("OptionPane.inputDialogTitle",pick("Input","Input","输入","உள்ளீடு"));
        String[] keys={"yesButtonText","noButtonText","okButtonText","cancelButtonText"};
        String[] values={pick("Yes","Ya","是","ஆம்"),pick("No","Tidak","否","இல்லை"),pick("OK","OK","确定","சரி"),pick("Cancel","Batal","取消","ரத்து")};
        for(int i=0;i<keys.length;i++) UIManager.put("OptionPane."+keys[i],values[i]);
        UIManager.put("OptionPane.messageFont",new Font(Font.DIALOG,Font.PLAIN,14));
        UIManager.put("OptionPane.buttonFont",new Font(Font.DIALOG,Font.PLAIN,14));
    }
    static void apply(Component c){
        if(c instanceof JLabel || c instanceof AbstractButton){
            JComponent j=(JComponent)c;
            String current=c instanceof JLabel?((JLabel)c).getText():((AbstractButton)c).getText();
            String original=(String)j.getClientProperty("inventory.original");
            if(original==null && (map.containsKey(current)||"≡  Food Inventory".equals(current))){original=current;j.putClientProperty("inventory.original",original);}
            if(original!=null){String v=original.startsWith("≡")?"≡  "+t("Food Inventory"):t(original);
                if(c instanceof JLabel)((JLabel)c).setText(v);else ((AbstractButton)c).setText(v);
                Font f=c.getFont();c.setFont(Theme.displayFont(v,f.getStyle(),f.getSize()));
                if(c instanceof JButton && j.getClientProperty("inventory.action")!=null){c.setPreferredSize(new Dimension(c.getFontMetrics(c.getFont()).stringWidth(v)+64,44));}
            }
        }
        if(c instanceof Container)for(Component child:((Container)c).getComponents())apply(child);
    }
}
