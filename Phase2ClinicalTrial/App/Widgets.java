package App;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MenuItem;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Text;


public class Widgets {
	
	public static void newLabel(Composite parent, String labelName, GridData labelLayout) {
		Label lbl = new Label(parent, SWT.NONE);
		lbl.setText(labelName);
		lbl.setLayoutData(labelLayout);
	}
	public static Text newInputVariable(Composite parent, Listener listener, GridData textLayout) {
		Text text = new Text(parent, SWT.BORDER);
		text.addListener(SWT.Verify, listener);
		text.setLayoutData(textLayout);
		return text;
	}
	public static Button newButton(Composite parent, String buttonName, int buttonStyle, GridData buttonLayout) {
		Button btn = new Button(parent, buttonStyle);
		btn.setText(buttonName);
		btn.setLayoutData(buttonLayout);
		return btn;
	}
	public static void newMenuItem(Menu menu, String s, SelectionListener listener) {
		MenuItem menuItem = new MenuItem(menu, SWT.PUSH);
		menuItem.setText(s);
		menuItem.addSelectionListener(listener);
	}
	public static Menu newMenu(Menu menuBar, String s) {
		MenuItem menuHeader = new MenuItem(menuBar, SWT.CASCADE);
		menuHeader.setText(s);
		Menu menu = new Menu(MainBoard.shell, SWT.DROP_DOWN);
		menuHeader.setMenu(menu);
		return menu;
	}
	public static void Error(Throwable err) {
		int style = SWT.ICON_INFORMATION;
		MessageBox messageBox = new MessageBox(MainBoard.shell, style);
		messageBox.setText("Error");
		messageBox.setMessage(err.getMessage());
		messageBox.open();
	}
	
	public static void Error(String msg) {
		int style = SWT.ICON_INFORMATION;
		MessageBox messageBox = new MessageBox(MainBoard.shell, style);
		messageBox.setText("Error");
		messageBox.setMessage(msg);
		messageBox.open();
	}
	
	public static Listener doubleListener() {
		return (new Listener() {
			public void handleEvent(Event e) {
				String string = e.text;
				char[] chars = new char[string.length()];
				string.getChars(0, chars.length, chars, 0);
				for (int i = 0; i < chars.length; i++) {
					if (!(chars[i] == '.' || ('0' <= chars[i] && chars[i] <= '9'))) {
						e.doit = false;
						return;
					}
				}
			}
		});
	}
	public static Listener integerListener() {
		return (new Listener() {
			public void handleEvent(Event e) {
				String string = e.text;
				char[] chars = new char[string.length()];
				string.getChars(0, chars.length, chars, 0);
				for (int i = 0; i < chars.length; i++) {
					if (!( chars[i] =='-' || ('0' <= chars[i] && chars[i] <= '9'))) {
						e.doit = false;
						return;
					}
				}
			}
		});
	}
}
