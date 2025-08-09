package App;

import org.eclipse.jface.layout.TableColumnLayout;
import org.eclipse.jface.viewers.ColumnWeightData;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;

import SingleStageDesign.SingleStageBinomial;
import SingleStageDesign.SingleStageDesign;
import SingleStageDesign.SingleStageFisher;

public class SingleStageOutputWrapper {
	private ScrolledComposite resultComposite;
	private SingleStageDesign s1;
	private int nRow;

	public SingleStageOutputWrapper(ScrolledComposite resultComposite) {
		this.resultComposite = resultComposite;
	}

	public void Render(double alpha, double beta, double px, double py, int N, String type) {
		clearOutput();
		if (type == "Fisher") {
			s1 = new SingleStageFisher(alpha, beta, px, py, N);
			nRow = 3;
		} else {
			s1 = new SingleStageBinomial(alpha, beta, px, py, N);
			nRow = 4;
		}

		Composite resultWrapper = new Composite(resultComposite, SWT.NONE);
		resultWrapper.setLayout(new GridLayout(2, true));

		ScrolledComposite resultTable = new ScrolledComposite(resultWrapper, SWT.NONE);
		resultTable.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		resultTable.setExpandHorizontal(true);
		resultTable.setExpandVertical(true);
		resultTable(resultTable);
		resultTable.addListener(SWT.Resize, new Listener() {
			public void handleEvent(Event e) {
				resultTable(resultTable);
			}
		});

		if(type == "Fisher") {
			ScrolledComposite rejTable = new ScrolledComposite(resultWrapper, SWT.NONE);
			rejTable.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
			rejTable.setExpandHorizontal(true);
			rejTable.setExpandVertical(true);
			rejectionTable(rejTable);
		}
		resultComposite.setContent(resultWrapper);
	}

	public void helpPage() {
		clearOutput();
		Label initMsg = new Label(resultComposite, SWT.NONE);
		initMsg.setText("\nRandomized Phase II Clinical Trials - Single Stage Design\n\n"
				+ "    Calculate the optimal sample size of a design satisfying the requirements based on Fisher's exact test or Binomial test\n"
				+ "    X: number of responders of arm x\n" + "    Y: number of responders of arm y\n"
				+ "    px: response probability of arm x\n" + "    py: response probability of arm y\n"
				+ "    H0: px = py\n" + "    Ha: px > py\n" + "\n    Input:\n"
				+ "    - alpha: maximal type I error rate of the test\n"
				+ "    - beta: maximal type II error rate of the test\n"
				+ "    - max N: maximal sample size available\n" + "\n    Output:\n"
				+ "    - Optimal sample size of a design satisfying the requirements\n"
				+ "    - Significance level: marginal type I error rate\n" + "    - Power: marginal power\n"
				+ "    - Critical value for rejecting H0. Reject H0 if X - Y >= a. Provide a table of critical values if type is Fisher\n");
		resultComposite.setContent(initMsg);
	}

	public void clearOutput() {
		if (resultComposite.getChildren().length > 0) {
			resultComposite.getChildren()[0].dispose();
		}
	}

	private void resultTable(ScrolledComposite tableComposite) {
		if (tableComposite.getChildren().length > 0) {
			tableComposite.getChildren()[0].dispose();
		}
		Composite tableWrapper = new Composite(tableComposite, SWT.NONE);
		Table table = new Table(tableWrapper, SWT.SINGLE | SWT.FULL_SELECTION | SWT.V_SCROLL);
		table.addListener(SWT.MeasureItem, new Listener() {
			public void handleEvent(Event event) {
				int height = tableComposite.getClientArea().height;
				event.height = height / nRow;
			}
		});
		TableColumn c1 = new TableColumn(table, SWT.LEFT);
		TableColumn c2 = new TableColumn(table, SWT.CENTER);
		TableColumn c3 = new TableColumn(table, SWT.CENTER);
		table.setLinesVisible(true);
		table.setHeaderVisible(false);
		TableItem item;
		item = new TableItem(table, SWT.CENTER);
		item.setText(1, "Optimal Sample Size");
		item.setText(2, String.format("%d", s1.n));
		if(nRow == 4) {
			item = new TableItem(table, SWT.CENTER);
			item.setText(1, "Critical Value");
			item.setText(2, String.format("%d", ((SingleStageBinomial) s1).a));
		}
		item = new TableItem(table, SWT.CENTER);
		item.setText(1, "Significance Level");
		item.setText(2, String.format("%.4f", s1.trueAlpha));
		item = new TableItem(table, SWT.CENTER);
		item.setText(1, "Power");
		item.setText(2, String.format("%.4f", s1.power));
		TableColumnLayout tLayout = new TableColumnLayout();
		int c1w = c1.getWidth();
		tLayout.setColumnData(c1, new ColumnWeightData(0, c1w));
		int c2w = c2.getWidth();
		tLayout.setColumnData(c2, new ColumnWeightData(40, c2w));
		int c3w = c3.getWidth();
		tLayout.setColumnData(c3, new ColumnWeightData(60, c3w));
		tableWrapper.setLayout(tLayout);
		tableComposite.setContent(tableWrapper);
	}

	private void rejectionTable(ScrolledComposite tableComposite) {
		if (tableComposite.getChildren().length > 0) {
			tableComposite.getChildren()[0].dispose();
		}
		Composite tableWrapper = new Composite(tableComposite, SWT.NONE);
		Table table = new Table(tableWrapper, SWT.SINGLE | SWT.FULL_SELECTION | SWT.V_SCROLL);
		table.addListener(SWT.MeasureItem, new Listener() {
			public void handleEvent(Event event) {
				event.height = event.gc.getFontMetrics().getHeight() * 2;
			}
		});
		TableColumn c1 = new TableColumn(table, SWT.LEFT);
		TableColumn c2 = new TableColumn(table, SWT.CENTER);
		TableColumn c3 = new TableColumn(table, SWT.CENTER);
		table.setLinesVisible(true);
		table.setHeaderVisible(false);
		TableItem item = new TableItem(table, SWT.CENTER);
		item.setText(1, "Total number of responses");
		item.setText(2, "Critical Value");
		for (int i = 0; i <= 2 * s1.n; i++) {
			item = new TableItem(table, SWT.CENTER);
			item.setText(1, String.format("%d", i));
			int rejBound = ((SingleStageFisher) s1).cdt[i].a;
			int min_x = (int) Math.ceil((i + rejBound) / 2.0);
			if (min_x <= i && min_x <= s1.n) {
				item.setText(2, String.format("%d", rejBound));
			} else {
				item.setText(2, "NA");
			}
			//item.setText(2, String.format("%.4f", ((SingleStageFisher) s1).cdt[i].Power(s1.theta)));
		}
		TableColumnLayout tLayout = new TableColumnLayout();
		int c1w = c1.getWidth();
		tLayout.setColumnData(c1, new ColumnWeightData(0, c1w));
		int c2w = c2.getWidth();
		tLayout.setColumnData(c2, new ColumnWeightData(40, c2w));
		int c3w = c3.getWidth();
		tLayout.setColumnData(c3, new ColumnWeightData(60, c3w));
		tableWrapper.setLayout(tLayout);
		tableComposite.setContent(tableWrapper);
	}

}