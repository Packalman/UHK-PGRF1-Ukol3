package view.gui;

import javax.swing.*;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.JTextComponent;
import javax.swing.text.PlainDocument;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class Sidebar extends JPanel {
    private static final Color DIVIDER = new Color(0x3A3E43);
    private static final Color BACKGROUND = new Color(0x25282C);

    private final JTextComponent posXTextArea;
    private final JTextComponent posYTextArea;
    private final JTextComponent posZTextArea;
    private final JTextComponent scaleXTextArea;
    private final JTextComponent scaleYTextArea;
    private final JTextComponent scaleZTextArea;
    private final JTextComponent rotYawTextArea;
    private final JTextComponent rotPitchTextArea;
    private final JTextComponent rotRollTextArea;
    private final JTextComponent curveDetailTextArea;
    private final JPanel controls;

    private final List<SidebarUpdateListener> listeners = new ArrayList<>();

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=- Constructors -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Sidebar() {
        super(new BorderLayout());
        setOpaque(true);
        setFocusable(true);
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, DIVIDER),
                BorderFactory.createEmptyBorder(10, 6, 4, 6)
        ));

        controls = new JPanel();
        controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));
        /*new FlowLayout(FlowLayout.LEADING, 0, 6)*/
        controls.setOpaque(false);

        registerLabel("Pozice");
        posXTextArea = registerTextArea("<html>Pozice <span color='red'>X</span>:</html>", "Nastavení pozice na ose X");
        posYTextArea = registerTextArea("<html>Pozice <span color='green'>Y</span>:</html>", "Nastavení pozice na ose Y");
        posZTextArea = registerTextArea("<html>Pozice <span color='blue'>Z</span>:</html>", "Nastavení pozice na ose Z");
        initializeDecimalNumericTextArea(posXTextArea);
        initializeDecimalNumericTextArea(posYTextArea);
        initializeDecimalNumericTextArea(posZTextArea);

        registerLabel("Škála");
        scaleXTextArea = registerTextArea("<html>Škála <span color='red'>X</span>:</html>", "Nastavení škály na ose X");
        scaleYTextArea = registerTextArea("<html>Škála <span color='green'>Y</span>:</html>", "Nastavení škály na ose Y");
        scaleZTextArea = registerTextArea("<html>Škála <span color='blue'>Z</span>:</html>", "Nastavení škály na ose Z");
        initializeDecimalNumericTextArea(scaleXTextArea);
        initializeDecimalNumericTextArea(scaleYTextArea);
        initializeDecimalNumericTextArea(scaleZTextArea);

        registerLabel("Rotace");
        rotYawTextArea = registerTextArea("Rotace Yaw: ", "Nastavení rotace 'Yaw'");
        rotPitchTextArea = registerTextArea("Rotace Pitch: ", "Nastavení rotace 'Pitch'");
        rotRollTextArea = registerTextArea("Rotace Roll: ", "Nastavení rotace 'Roll'");
        initializeDecimalNumericTextArea(rotYawTextArea);
        initializeDecimalNumericTextArea(rotPitchTextArea);
        initializeDecimalNumericTextArea(rotRollTextArea);

        registerLabel("Detail křivky");
        curveDetailTextArea = registerTextArea("Detail křivky: ", "Počet segmentů úsečke, ze kterých se skládá");
        initializeCurveDetailTextArea(curveDetailTextArea);



        JPanel controlsContainer = new JPanel();
        controlsContainer.setLayout(new BorderLayout(0, 0));
        controlsContainer.setOpaque(false);
        controlsContainer.add(controls, BorderLayout.NORTH);

        add(controlsContainer, BorderLayout.WEST);
    }

    private JLabel registerLabel(String text){
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
        label.setForeground(Color.WHITE);

        var row = new JPanel();
        row.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);

        row.add(label);
        controls.add(row);
        return label;
    }

    private JTextComponent registerTextArea(String name, String tooltip){
        JTextComponent textArea = new JTextField("", 8);

        var row = new JPanel();
        row.setLayout(new FlowLayout(FlowLayout.LEFT, 7, 0));
        row.setOpaque(false);

        var control = new JPanel();
        control.setLayout(new BorderLayout(0, 0));
        control.setOpaque(false);

        control.add(textArea, BorderLayout.NORTH);

        var label = new JLabel(name);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
        label.setForeground(Color.LIGHT_GRAY);
        label.setToolTipText(tooltip);

        row.add(label);
        row.add(control);
        controls.add(row);
        controls.add(Box.createVerticalStrut(7));

        return textArea;
    }

    private void initializeDecimalNumericTextArea(JTextComponent textArea) {
        String allowedChars = "0123456789-.";
        textArea.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str.length()==1) {
                    if (allowedChars.contains(str))
                        super.insertString(offs, str, a);
                    if (str.equals(","))
                        super.insertString(offs, ".", a);
                }
                else if (getLength() == 0){
                    try{
                        Double.parseDouble(str);
                        super.insertString(offs, str, a);
                    }
                    catch (Exception _) {}
                }
                else {
                    var s = getText(0, getLength()) + str;
                    StringBuilder toInsert = new StringBuilder();
                    boolean success = true;
                    for (int i = 0; i < s.length(); i++) {
                        var sub = s.substring(i, i+1);
                        if (allowedChars.contains(sub)){
                            toInsert.append(sub);
                        } else if (sub.equals(",")) {
                            toInsert.append(".");
                        }
                        else {
                            i = s.length();
                            success = false;
                        }
                    }

                    if (success)
                        super.insertString(offs, toInsert.toString(), a);
                }
            }
        });
        textArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                try{
                    double value = Double.parseDouble(textArea.getText());
                    textArea.setText(String.valueOf(value));
                }
                catch (NumberFormatException exception){
                    textArea.setText("0.0");
                }
                updateListeners();
            }
        });
        textArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER)
                {
                    try{
                        double value = Double.parseDouble(textArea.getText());
                        textArea.setText(String.valueOf(value));
                    }
                    catch (NumberFormatException exception){
                        textArea.setText("0.0");
                    }
                    updateListeners();
                }
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE){
                    textArea.setText("0.0");
                    updateListeners();
                }
                super.keyReleased(e);
            }
        });
        textArea.setText("0.0");
    }

    private void initializeCurveDetailTextArea(JTextComponent textArea) {
        String allowedChars = "0123456789";
        textArea.setDocument(new PlainDocument() {
            @Override
            public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
                if (str.length()==1) {
                    if (allowedChars.contains(str))
                        super.insertString(offs, str, a);
                }
                else if (getLength() == 0){
                    try{
                        var i = Integer.parseInt(str);
                        if (i>0)
                            super.insertString(offs, str, a);
                    }
                    catch (Exception _) {}
                }
                else {
                    var s = getText(0, getLength()) + str;
                    StringBuilder toInsert = new StringBuilder();
                    boolean success = true;
                    for (int i = 0; i < s.length(); i++) {
                        var sub = s.substring(i, i+1);
                        if (allowedChars.contains(sub)){
                            toInsert.append(sub);
                        }
                        else {
                            i = s.length();
                            success = false;
                        }
                    }

                    if (success)
                        super.insertString(offs, toInsert.toString(), a);
                }
            }
        });
        textArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                try{
                    int value = Integer.parseInt(textArea.getText());
                    if (value<1)
                        throw new NumberFormatException("Too small number");
                    textArea.setText(String.valueOf(value));
                }
                catch (NumberFormatException _){
                    textArea.setText("1");
                }
                updateListeners();
            }
        });
        textArea.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER)
                {
                    try{
                        int value = Integer.parseInt(textArea.getText());
                        if (value < 1)
                            throw new NumberFormatException("Too small number");
                        textArea.setText(String.valueOf(value));
                    }
                    catch (NumberFormatException _){
                        textArea.setText("1");
                    }
                    updateListeners();
                }
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE){
                    textArea.setText("1");
                    updateListeners();
                }
                super.keyReleased(e);
            }
        });
        textArea.setText("1");
    }

    public void addListener(SidebarUpdateListener listener) {
        listeners.add(listener);
    }

    public void removeListener(SidebarUpdateListener listener) {
        listeners.remove(listener);
    }

    private void updateListeners() {
        for (var l : listeners) {
            l.sidebarUpdated();
        }
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public JTextComponent getPosXTextArea() {
        return posXTextArea;
    }

    public JTextComponent getPosYTextArea() {
        return posYTextArea;
    }

    public JTextComponent getPosZTextArea() {
        return posZTextArea;
    }

    public JTextComponent getScaleXTextArea() {
        return scaleXTextArea;
    }

    public JTextComponent getScaleYTextArea() {
        return scaleYTextArea;
    }

    public JTextComponent getScaleZTextArea() {
        return scaleZTextArea;
    }

    public JTextComponent getRotYawTextArea() {
        return rotYawTextArea;
    }

    public JTextComponent getRotPitchTextArea() {
        return rotPitchTextArea;
    }

    public JTextComponent getRotRollTextArea() {
        return rotRollTextArea;
    }

    public JTextComponent getCurveDetailTextArea() {
        return curveDetailTextArea;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension preferredSize = super.getPreferredSize();
        preferredSize.width = 256;
        return preferredSize;
    }

    public interface SidebarUpdateListener {
        void sidebarUpdated();
    }
}
