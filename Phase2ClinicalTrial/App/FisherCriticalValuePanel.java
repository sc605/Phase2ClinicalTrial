package App;

import org.eclipse.jface.layout.TableColumnLayout;
import org.eclipse.jface.resource.FontDescriptor;
import org.eclipse.jface.viewers.ColumnWeightData;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;

import SingleStageDesign.Utility;
import TwoStageDeisgn.FisherFixedN;
import TwoStageDeisgn.TwoStageFixedN;

public class FisherCriticalValuePanel implements Panel {
	ScrolledComposite tableComposite1;
	ScrolledComposite tableComposite2;

	public FisherCriticalValuePanel(CTabFolder tabFolder, CTabItem item, FisherFixedN design) {
		Composite panel = new Composite(tabFolder, SWT.NONE);
		panel.setLayout(new GridLayout(5, true));

		tableComposite1 = new ScrolledComposite(panel, SWT.H_SCROLL | SWT.V_SCROLL);
		tableComposite1.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		tableComposite1.setExpandHorizontal(true);
		tableComposite1.setExpandVertical(true);
		tableComposite1.setContent(infoTable(design));
		tableComposite1.addListener(SWT.Resize, new Listener() {
			public void handleEvent(Event e) {
				tableComposite1.setContent(infoTable(design));
			}
		});

		tableComposite2 = new ScrolledComposite(panel, SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL);
		tableComposite2.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 4, 1));
		tableComposite2.setExpandHorizontal(true);
		tableComposite2.setExpandVertical(true);
		tableComposite2.setContent(aTable(design));
		tableComposite2.addListener(SWT.Resize, new Listener() {
			public void handleEvent(Event e) {
				tableComposite2.setContent(aTable(design));
			}
		});

		item.setControl(panel);
	}

	private Composite infoTable(TwoStageFixedN design) {
		if (tableComposite1.getChildren().length > 0) {
			tableComposite1.getChildren()[0].dispose();
		}
		Composite tableWrapper = new Composite(tableComposite1, SWT.NONE);
		Table table = new Table(tableWrapper, SWT.SINGLE | SWT.FULL_SELECTION | SWT.H_SCROLL | SWT.V_SCROLL);
		table.addListener(SWT.MeasureItem, new Listener() {
			public void handleEvent(Event event) {
				int height = tableComposite1.getClientArea().height;
				event.height = height / 6;
			}
		});
		TableColumn c1 = new TableColumn(table, SWT.LEFT);
		TableColumn c2 = new TableColumn(table, SWT.CENTER);
		TableColumn c3 = new TableColumn(table, SWT.CENTER);
		table.setLinesVisible(true);
		table.setHeaderVisible(false);
		TableItem item = new TableItem(table, SWT.BEGINNING);
		item.setText(1, "Maximal Sample size");
		item.setText(2, String.format("%d", design.n));
		item = new TableItem(table, SWT.BEGINNING);
		item.setText(1, "Stage 1 Sample Size");
		item.setText(2, String.format("%d", design.n1));
		item = new TableItem(table, SWT.BEGINNING);
		item.setText(1, "Stage 1 \n Lower Bound");
		item.setText(2, String.format("%d", design.a1-1));
		item = new TableItem(table, SWT.BEGINNING);
		item.setText(1, "Stage 1 \n Upper Bound");
		item.setText(2, String.format("%d", design.b1+1));
		item = new TableItem(table, SWT.BEGINNING);
		item.setText(1, "Stage 1 \n # of Responders");
		item.setText(2, String.format("z1"));
		item = new TableItem(table, SWT.CENTER);
		item.setText(1, "Stage 2 \n # of Responders");
		item.setText(2, String.format("z2"));
		TableColumnLayout tLayout = new TableColumnLayout();
		int c1w = c1.getWidth();
		tLayout.setColumnData(c1, new ColumnWeightData(0, c1w));
		int c2w = c2.getWidth();
		tLayout.setColumnData(c2, new ColumnWeightData(60, c2w));
		int c3w = c3.getWidth();
		tLayout.setColumnData(c3, new ColumnWeightData(40, c3w));
		tableWrapper.setLayout(tLayout);
		return tableWrapper;
	}

//	private Composite a1Table(TwoStageFixedN design) {
//		if(tableComposite2.getChildren().length > 0) {
//			tableComposite2.getChildren()[0].dispose();
//		}
//		Composite tableWrapper = new Composite(tableComposite2, SWT.NONE);
//		tableWrapper.setLayout(new GridLayout());
//		Widgets.newLabel(tableWrapper, "Stage 1 Critical Value Table", new GridData(SWT.LEFT, SWT.CENTER, false, false));
//		Composite tableWrapper2 = new Composite(tableWrapper, SWT.NONE);
//		tableWrapper2.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
//		Table table = new Table(tableWrapper2, SWT.FULL_SELECTION | SWT.H_SCROLL | SWT.V_SCROLL);
//		table.addListener(SWT.MeasureItem, new Listener() {
//			public void handleEvent(Event event) {
//				event.height = event.gc.getFontMetrics().getHeight() * 3;
//			}
//		});
//		TableColumn c1 = new TableColumn(table, SWT.LEFT);
//		TableColumn c2 = new TableColumn(table, SWT.LEFT);
//		TableColumn c3 = new TableColumn(table, SWT.CENTER);
//		table.setLinesVisible(true);
//		table.setHeaderVisible(false);
//		TableItem item = new TableItem(table, SWT.CENTER);
//		FontDescriptor boldDescriptor = FontDescriptor.createFrom(item.getFont()).setStyle(SWT.BOLD);
//		Font boldFont = boldDescriptor.createFont(MainBoard.display);
//		item.setFont(boldFont);
//		item.setText(1, "z1");
//		item.setText(2, "a1");
//		for (int i = 0; i <= 2 * design.n1; i++) {
//			item = new TableItem(table, SWT.CENTER);
//			boldDescriptor = FontDescriptor.createFrom(item.getFont()).setStyle(SWT.BOLD);
//			boldFont = boldDescriptor.createFont(MainBoard.display);
//			item.setFont(1, boldFont);
//			item.setText(1, String.format("%d", i));
//			int rejBound = design.FirstStageRejectionBound(i);
//			item.setText(2, String.format("%d", rejBound));
////			int min_x = (int) Math.ceil((i + rejBound) / 2.0);
////			if (min_x <= i && min_x <= design.n1) {
////				item.setText(2, String.format("%d", rejBound));
////			} else {
////				item.setText(2, "NA");
////			}
//		}
//		TableColumnLayout tLayout = new TableColumnLayout();
//		int c1w = c1.getWidth();
//		tLayout.setColumnData(c1, new ColumnWeightData(0, c1w));
//		int c2w = c2.getWidth();
//		tLayout.setColumnData(c2, new ColumnWeightData(40, c2w));
//		int c3w = c3.getWidth();
//		tLayout.setColumnData(c3, new ColumnWeightData(60, c3w));
//		tableWrapper2.setLayout(tLayout);
//		return tableWrapper;
//	}

	private Composite aTable(FisherFixedN design) {
		if (tableComposite2.getChildren().length > 0) {
			tableComposite2.getChildren()[0].dispose();
		}
		int n = design.n;
		int n1 = design.n1;
		int n2 = n - n1;
		Composite tableWrapper = new Composite(tableComposite2, SWT.NONE);
		tableWrapper.setLayout(new GridLayout());
		Widgets.newLabel(tableWrapper, "Stage 2 Critical Value Table",
				new GridData(SWT.LEFT, SWT.CENTER, false, false));
		Composite tableWrapper2 = new Composite(tableWrapper, SWT.NONE);
		tableWrapper2.setLayout(new GridLayout());
		tableWrapper2.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		Table table = new Table(tableWrapper2, SWT.FULL_SELECTION | SWT.H_SCROLL | SWT.V_SCROLL);
		table.addListener(SWT.MeasureItem, new Listener() {
			public void handleEvent(Event event) {
				event.height = event.gc.getFontMetrics().getHeight() * 3;
				event.width = 50;
			}
		});
		table.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		for (int i = 0; i < 2 * n2 + 2; i++) {
			new TableColumn(table, SWT.CENTER);
		}
		table.setLinesVisible(true);
		table.setHeaderVisible(false);
		TableItem tabItem = new TableItem(table, SWT.BEGINNING);
		FontDescriptor boldDescriptor = FontDescriptor.createFrom(tabItem.getFont()).setStyle(SWT.BOLD);
		Font boldFont = boldDescriptor.createFont(MainBoard.display);
		tabItem.setFont(boldFont);
		tabItem.setText(0, "z1 \\ z2=");
		for (int i = 1; i < 2 * n2 + 2; i++) {
			tabItem.setText(i, String.format("%d", i - 1));
		}
		for (int i = 0; i < 2 * n1 + 1; i++) {
			tabItem = new TableItem(table, SWT.BEGINNING);
			boldDescriptor = FontDescriptor.createFrom(tabItem.getFont()).setStyle(SWT.BOLD);
			boldFont = boldDescriptor.createFont(MainBoard.display);
			tabItem.setFont(0, boldFont);
			tabItem.setText(0, String.format("%d", i));
			for (int j = 1; j < 2 * n2 + 2; j++) {
				String otherinfo = "";
				switch (otherinfo) {
				case "power":
					tabItem.setText(j, String.format("%.4f", design.cdt1[i].cdt2[j - 1].power));
					break;
				case "trueAlpha":
					tabItem.setText(j, String.format("%.4f", design.cdt1[i].cdt2[j - 1].trueAlpha));
					break;
				case "Prob under H0":
					tabItem.setText(j, String.format("%.4f", Utility.MarginalProb_Z(n1, i, design.py, design.py)
							* Utility.MarginalProb_Z(n2, j - 1, design.py, design.py)));
					break;
				case "Prob under H1":
					tabItem.setText(j, String.format("%.4f", Utility.MarginalProb_Z(n1, i, design.px, design.py)
							* Utility.MarginalProb_Z(n2, j - 1, design.px, design.py)));
					break;
				default:
					tabItem.setText(j, String.format("%d", design.SecondStageRejectionBound(i, j - 1)));
				}
			}
		}
		for (int loopIndex = 0; loopIndex < 2 * n2 + 2; loopIndex++) {
			table.getColumn(loopIndex).pack();
		}
		return tableWrapper;

	}

	public void helpPage() {
	}

	public void clearInput() {
	}

	public void exampleInput() {
	}

	public void clearOutput() {
	}

}