package App;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabFolder2Adapter;
import org.eclipse.swt.custom.CTabFolderEvent;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Menu;
import org.eclipse.swt.widgets.MessageBox;
import org.eclipse.swt.widgets.Shell;

public class MainBoard {

	static Display display;
	static Shell shell;
	static CTabFolder tabFolder;
	static List<Panel> panels = new ArrayList<Panel>();

	public MainBoard() {
		display = new Display();
		shell = new Shell(display);
		shell.setText("Randomized Phase II Cancer Clinical Trials");
		shell.setSize(1200, 700);
		shell.setLayout(new GridLayout());

		Menu menuBar = new Menu(shell, SWT.BAR);


		Menu fileMenu = Widgets.newMenu(menuBar, "File");
		Widgets.newMenuItem(fileMenu, "Exit", new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				shell.close();
			}
		});


		Menu editMenu = Widgets.newMenu(menuBar, "Edit");
		Widgets.newMenuItem(editMenu, "Example input", new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				int i = tabFolder.getSelectionIndex();
				if (i >= 0) {
					panels.get(i).exampleInput();
				}
			}
		});
		Widgets.newMenuItem(editMenu, "Clear input", new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				int i = tabFolder.getSelectionIndex();
				if (i >= 0) {
					panels.get(i).clearInput();
				}
			}
		});
//		Widgets.newMenuItem(editMenu, "Clear output", new SelectionAdapter() {
//			public void widgetSelected(SelectionEvent event) {
//				int i = tabFolder.getSelectionIndex();
//				if (i >= 0) {
//					panels.get(i).clearOutput();
//				}
//			}
//		});
		
		Menu analysisMenu = Widgets.newMenu(menuBar, "Analysis");
		Widgets.newMenuItem(analysisMenu, "Single stage analysis", new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				CTabItem item = new CTabItem(tabFolder, SWT.CLOSE);
				item.setText("Single Stage Analysis");
				panels.add(new SingleStagePanel(tabFolder, item));
				tabFolder.setSelection(item);
			}
		});
		Widgets.newMenuItem(analysisMenu, "Two stage analysis - Fisher", new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				CTabItem item = new CTabItem(tabFolder, SWT.CLOSE);
				item.setText("Two Stage Analysis - Fisher");
				panels.add(new TwoStagePanel(tabFolder, item, "Fisher"));
				tabFolder.setSelection(item);
			}
		});
		Widgets.newMenuItem(analysisMenu, "Two stage analysis - Binomial", new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				CTabItem item = new CTabItem(tabFolder, SWT.CLOSE);
				item.setText("Two Stage Analysis - Binomial");
				panels.add(new TwoStagePanel(tabFolder, item, "Binomial"));
				tabFolder.setSelection(item);
			}
		});

		Menu helpMenu = Widgets.newMenu(menuBar, "Help");
		Widgets.newMenuItem(helpMenu, "About", new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {

			}
		});
		Widgets.newMenuItem(helpMenu, "Help page", new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				int i = tabFolder.getSelectionIndex();
				if (i >= 0) {
					panels.get(i).helpPage();
				}
			}
		});

		shell.setMenuBar(menuBar);

		tabFolder = new CTabFolder(shell, SWT.NONE);
		tabFolder.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		tabFolder.setSimple(false);

		tabFolder.addCTabFolder2Listener(new CTabFolder2Adapter() {
			@Override
			public void close(CTabFolderEvent event) {
				int i = tabFolder.getSelectionIndex();
				if (i >= 0) {
					panels.remove(i);
				}
			}
		});
		
		CTabItem item = new CTabItem(tabFolder, SWT.CLOSE);
		item.setText("Two Stage Analysis - Fisher");
		panels.add(new TwoStagePanel(tabFolder, item, "Fisher"));
		tabFolder.setSelection(item);

		shell.addListener(SWT.Traverse, event -> {
			switch (event.detail) {
			case SWT.TRAVERSE_ESCAPE:
				shell.close();
				event.detail = SWT.TRAVERSE_NONE;
				event.doit = false;
				break;
			}
		});
		shell.addListener(SWT.Close, event -> {
			int style = SWT.APPLICATION_MODAL | SWT.YES | SWT.NO;
			MessageBox messageBox = new MessageBox(shell, style);
			messageBox.setText("Exit");
			messageBox.setMessage("Exit the program?");
			event.doit = messageBox.open() == SWT.YES;
		});
		shell.open();
		while (!shell.isDisposed()) {
			if (!display.readAndDispatch())
				display.sleep();
		}
		display.dispose();
	}

	public static void main(String[] args) {
		new MainBoard();
	}

}
