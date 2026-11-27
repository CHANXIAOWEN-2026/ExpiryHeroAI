package expiryhero.gui;
import java.awt.*;
import java.util.*;
import javax.swing.*;
final class InventoryLanguage {
    private static int index=0;
    private static final Map<String,String[]> map=new HashMap<>();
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
    }
    static void set(String code){index=Arrays.asList("en","ms","zh","ta").indexOf(code);if(index<0)index=0;}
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
