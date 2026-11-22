package expiryhero;

import java.awt.Color;
import javax.swing.table.DefaultTableCellRenderer;

/** Module owner: xw. Inherit Swing's table cell and override how it shows each status. */
public class StatusCellRenderer extends DefaultTableCellRenderer {
    private static final long serialVersionUID = 1L;

    /** Keep the original status text and give each date range a readable colour. */
    @Override
    protected void setValue(Object value) {
        super.setValue(value);
        setHorizontalAlignment(CENTER);
        if ("Past Date".equals(value)) {
            setBackground(new Color(255, 222, 220));
            setForeground(new Color(131, 36, 40));
        } else if ("Expiring Soon".equals(value)) {
            setBackground(new Color(255, 232, 197));
            setForeground(new Color(135, 63, 0));
        } else {
            setBackground(new Color(220, 240, 223));
            setForeground(new Color(31, 96, 49));
        }
    }
}
