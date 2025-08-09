package App;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Label;

import TwoStageDeisgn.FisherFixedN;
import TwoStageDeisgn.NoFeasibleDesignsException;
import TwoStageDeisgn.TwoStageDesign;

public class TwoStageOutputWrapper {
	private ScrolledComposite resultComposite;
//	private Button nText;
	private static int[] nChosen = new int[1];

	public TwoStageOutputWrapper(ScrolledComposite resultComposite) {
		this.resultComposite = resultComposite;
	}

	public void Render(TwoStageDesign s2, String type) throws NoFeasibleDesignsException {

		Composite resultWrapper = new Composite(resultComposite, SWT.NONE);
		resultWrapper.setLayout(new GridLayout(4, true));

		Canvas graph = new Canvas(resultWrapper, SWT.NONE);
		graph.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 3, 1));

		Composite textContent = new Composite(resultWrapper, SWT.NONE);
		textContent.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1));
		textContent.setLayout(new GridLayout());

//		Composite header = new Composite(textContent, SWT.NONE);
//		header.setLayoutData(new GridData(SWT.FILL, SWT.FILL, false, false));
//		header.setLayout(new GridLayout(2, false));
//		Widgets.newLabel(header, "Maximal sample size: ", new GridData(SWT.LEFT, SWT.CENTER, false, false));
//		nText = Widgets.newButton(header, "", SWT.BORDER, new GridData(50, SWT.DEFAULT));
		// Button btnFixN = Widgets.newButton(header, "Run", SWT.PUSH, new GridData(100, SWT.DEFAULT));

		ScrolledComposite tableFixN = new ScrolledComposite(textContent, SWT.NONE);
		tableFixN.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		tableFixN.setExpandHorizontal(true);
		tableFixN.setExpandVertical(true);

		Widgets.newLabel(textContent, "", new GridData());
		GridData gridData = new GridData(SWT.CENTER, SWT.CENTER, true, false);
		gridData.widthHint = 200;
		gridData.heightHint = 40;
		Button btnShowAdmissable = Widgets.newButton(textContent, "Show admissable designs", SWT.PUSH, gridData);
		Widgets.newLabel(textContent, "", new GridData());
		
		InteractivePlot it = new InteractivePlot(s2);
		TwoStageOutputTable table = new TwoStageOutputTable(tableFixN, s2, type);
//		nText.setText(String.format("%d", s2.optimalN()));
		nChosen[0] = s2.optimalN();
		it.draw(graph, nChosen, table);
		table.makeTable(s2.Optimal());

		btnShowAdmissable.addSelectionListener(new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				it.showAdmissable(graph);
				
			}
		});
		
		if(type == "Fisher") {
			gridData = new GridData(SWT.CENTER, SWT.CENTER, true, false);
			gridData.widthHint = 200;
			gridData.heightHint = 40;
			Button btnShowCriticalValueTable = Widgets.newButton(textContent, "Show critical value table", SWT.PUSH, gridData);
			Widgets.newLabel(textContent, "", new GridData());
			btnShowCriticalValueTable.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent event) {
//					int n = Integer.parseInt(nText.getText());
					int n = nChosen[0];
					FisherFixedN designN = (FisherFixedN) s2.designs[n - s2.minN];
					CTabItem item = new CTabItem(MainBoard.tabFolder, SWT.CLOSE);
					item.setText("Critical Values for Fisher's design at n = " + n);
					MainBoard.panels.add(new FisherCriticalValuePanel(MainBoard.tabFolder, item, designN));
					MainBoard.tabFolder.setSelection(item);
				}
			});
		}

		resultComposite.setContent(resultWrapper);
	}

	public void helpPage() {
		Label initMsg = new Label(resultComposite, SWT.NONE);
		initMsg.setText("\nRandomized Phase II Clinical Trials - Two Stage Design\n\n"
				+ "    Search Optimal, Minimax and Admissable designs based on Fisher's exact test\n"
				+ "    Xi: number of responders of arm x during stage i. X = X1 + X2\n"
				+ "    Yi: number of responders of arm y during stage i. Y = Y1 + Y2\n"
				+ "    px: response probability of arm x\n" + "    py: response probability of arm y\n"
				+ "    H0: px = py\n" + "    Ha: px > py\n" + "\n    Input:\n"
				+ "    - alpha: maximal type I error rate of the test\n"
				+ "    - beta: maximal type II error rate of the test\n"
				+ "    - max N: maximal sample size available for each arm\n"
				+ "\n    Output:\n" + "    - Optimal stage 1 sample size\n"
				+ "    - Expected samle size under the null hypothesis\n" + "    - Significance level: marginal type I error rate\n"
				+ "    - Power: marginal power\n"
				+ "    - A table of stage 2 rejection bounds");
		resultComposite.setContent(initMsg);
	}
	public void clearOutput() {
		if (resultComposite.getChildren().length > 0) {
			resultComposite.getChildren()[0].dispose();
		}
	}
}
