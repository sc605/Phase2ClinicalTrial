package App;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Text;

public class SingleStagePanel implements Panel {
	private Text pxText;
	private Text pyText;
	private Text alphaText;
	private Text betaText;
	private Text NText;
	private SingleStageOutputWrapper resultPanel;
	private String type;

	public SingleStagePanel(CTabFolder tabFolder, CTabItem item) {
		Composite panel = new Composite(tabFolder, SWT.NONE);
		panel.setLayout(new GridLayout(8, true));

		Composite controlPanelWrapper = new Composite(panel, SWT.NONE);
		controlPanelWrapper.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		controlPanelWrapper.setLayout(new GridLayout());

		Widgets.newLabel(controlPanelWrapper, "Good Response Rate (px)", new GridData());
		pxText = Widgets.newInputVariable(controlPanelWrapper, Widgets.doubleListener(), new GridData(75, 25));
		Widgets.newLabel(controlPanelWrapper, "Bad Response Rate (py)", new GridData());
		pyText = Widgets.newInputVariable(controlPanelWrapper, Widgets.doubleListener(), new GridData(75, 25));
		Widgets.newLabel(controlPanelWrapper, "Type I Error Rate", new GridData());
		alphaText = Widgets.newInputVariable(controlPanelWrapper, Widgets.doubleListener(), new GridData(75, 25));
		Widgets.newLabel(controlPanelWrapper, "Type II Error Rate", new GridData());
		betaText = Widgets.newInputVariable(controlPanelWrapper, Widgets.doubleListener(), new GridData(75, 25));
		Widgets.newLabel(controlPanelWrapper, "Maximal Sample Limit", new GridData());
		NText = Widgets.newInputVariable(controlPanelWrapper, Widgets.integerListener(), new GridData(75, 25));
		Group typeGroup = new Group(controlPanelWrapper, SWT.NONE);
		typeGroup.setLayout(new RowLayout(SWT.VERTICAL));
		typeGroup.setText("Design type");
		Button buttonFisher = new Button(typeGroup, SWT.RADIO);
		buttonFisher.setText("Fisher");
        Button buttonBinom = new Button(typeGroup, SWT.RADIO);
        buttonBinom.setText("Binomial");
        buttonFisher.setSelection(true);
		Widgets.newLabel(controlPanelWrapper, "", new GridData());
		GridData gridData = new GridData(SWT.LEFT, SWT.CENTER, true, false);
		gridData.widthHint = 85;
		gridData.heightHint = 25;
		Button btnRun = Widgets.newButton(controlPanelWrapper, "Run", SWT.PUSH, gridData);

		ScrolledComposite resultComposite = new ScrolledComposite(panel, SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL);
		resultComposite.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 7, 1));
		resultComposite.setExpandHorizontal(true);
		resultComposite.setExpandVertical(true);
		resultPanel = new SingleStageOutputWrapper(resultComposite);

		exampleInput();
		helpPage();

		type = "Fisher";
		buttonFisher.addSelectionListener(new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				try {
					type = "Fisher";
				} catch (IllegalArgumentException e) {
					Widgets.Error(e);
				}
			}
		});
		
		buttonBinom.addSelectionListener(new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				try {
					type = "Binomial";
				} catch (IllegalArgumentException e) {
					Widgets.Error(e);
				}
			}
		});
		
		btnRun.addSelectionListener(new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				try {
					double px = Double.parseDouble(pxText.getText());
					double py = Double.parseDouble(pyText.getText());
					double alpha = Double.parseDouble(alphaText.getText());
					double beta = Double.parseDouble(betaText.getText());
					int N = Integer.parseInt(NText.getText());
					resultPanel.Render(alpha, beta, px, py, N, type);
				} catch (IllegalArgumentException e) {
					Widgets.Error(e);
				}
			}
		});

		item.setControl(panel);
	}

	public void helpPage() {
		resultPanel.helpPage();
	}

	public void clearInput() {
		pxText.setText("");
		pyText.setText("");
		alphaText.setText("");
		betaText.setText("");
		NText.setText("");
	}

	public void exampleInput() {
		setInput(0.15, 0.2, 0.25, 0.05, 40);
	}

	public void clearOutput() {
		resultPanel.clearOutput();
	}

	private void setInput(double alpha, double beta, double px, double py, int N) {
		pxText.setText(String.format("%.2f", px));
		pyText.setText(String.format("%.2f", py));
		alphaText.setText(String.format("%.2f", alpha));
		betaText.setText(String.format("%.2f", beta));
		NText.setText(String.format("%d", N));
	}

}
