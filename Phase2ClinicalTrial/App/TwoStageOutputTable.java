package App;

import org.eclipse.jface.layout.TableColumnLayout;
import org.eclipse.jface.viewers.ColumnWeightData;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;

import TwoStageDeisgn.NoFeasibleDesignsException;
import TwoStageDeisgn.TwoStageDesign;
import TwoStageDeisgn.TwoStageFixedN;

public class TwoStageOutputTable {
	ScrolledComposite tableComposite;
	int[] admissibleN;
	String type;
	int nRow=10;
	public TwoStageOutputTable(ScrolledComposite tableComposite, TwoStageDesign s2, String type) throws NoFeasibleDesignsException{
		this.tableComposite = tableComposite;
		this.admissibleN = s2.admissibleN();
		this.type = type;
	}
	
	public void makeTable(TwoStageFixedN design) {
		tableComposite.setContent(tableComposite(design));
		tableComposite.addListener(SWT.Resize, new Listener() {
			public void handleEvent(Event e) {
				tableComposite.setContent(tableComposite(design));
			}
		});
	}
	
	private Composite tableComposite(TwoStageFixedN design) {
		if(tableComposite.getChildren().length > 0) {
			tableComposite.getChildren()[0].dispose();
		}
		Composite tableWrapper = new Composite(tableComposite, SWT.NONE);
		Table table = new Table(tableWrapper, SWT.SINGLE | SWT.FULL_SELECTION | SWT.H_SCROLL | SWT.V_SCROLL);
		table.addListener(SWT.MeasureItem, new Listener() {
			public void handleEvent(Event event) {
				int height = tableComposite.getClientArea().height;
				event.height = height/nRow;
			}
		});
		TableColumn c1 = new TableColumn(table, SWT.LEFT);
		TableColumn c2 = new TableColumn(table, SWT.CENTER);
		TableColumn c3 = new TableColumn(table, SWT.CENTER);
		table.setLinesVisible(true);
		table.setHeaderVisible(false);
		TableItem item;
		if(type == "Fisher") {
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Maximal Sample Size");
			item.setText(2, String.format("%d", design.n));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Stage 1 Sample Size");
			item.setText(2, String.format("%d", design.n1));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Weighted Expected Sample Size");
			item.setText(2, String.format("%.2f", design.WeightedEN));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Expected Sample Size Under H0");
			item.setText(2, String.format("%.2f", design.EN0));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Expected Sample Size Under H1");
			item.setText(2, String.format("%.2f", design.EN1));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Stage 1 Lower Bound");
			item.setText(2, String.format("%d", design.a1-1));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Stage 1 Upper Bound");
			item.setText(2, String.format("%d", design.b1+1));
		}else {
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Maximal Sample Size");
			item.setText(2, String.format("%d", design.n));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Stage 1 Sample Size");
			item.setText(2, String.format("%d", design.n1));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Expected Sample Size");
			item.setText(2, String.format("%.2f", design.EN0));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Stage 1 Critical Value");
			item.setText(2, String.format("%d", design.a1));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "Stage 2 Critical Value");
			item.setText(2, String.format("%d", design.a));
			item = new TableItem(table, SWT.BEGINNING);
			item.setText(1, "P[Early Stop | H1]");
			item.setText(2, String.format("%.4f", design.PET1));
			item = new TableItem(table, SWT.CENTER);
			item.setText(1, "P[Early Stop | H0]");
			item.setText(2, String.format("%.4f", design.PET0));
		}
		item = new TableItem(table, SWT.CENTER);
		item.setText(1, "Significance Level");
		item.setText(2, String.format("%.4f", design.trueAlpha));
		item = new TableItem(table, SWT.CENTER);
		item.setText(1, "Power");
		item.setText(2, String.format("%.4f", design.power));
		item = new TableItem(table, SWT.CENTER);
		item.setText(1, "Admissable");
		item.setText(2, "No");
		try {
			for(int i = 0; i < admissibleN.length; i++) {
				if(design.n == admissibleN[i]) {
					item.setText(2, "Yes");
					break;
				}
			}
		} catch (Exception e) {
		}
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
}
