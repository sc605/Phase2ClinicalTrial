package App;

import java.util.Stack;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.ScrolledComposite;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.layout.RowLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.ProgressBar;
import org.eclipse.swt.widgets.Text;

import SingleStageDesign.SingleStageBinomial;
import SingleStageDesign.SingleStageDesign;
import SingleStageDesign.SingleStageFisher;
import TwoStageDeisgn.BinomialFixedN;
import TwoStageDeisgn.FisherFixedN;
import TwoStageDeisgn.NoFeasibleDesignsException;
import TwoStageDeisgn.TwoStageDesign;
import TwoStageDeisgn.TwoStageFixedN;

public class TwoStagePanel implements Panel {
	private Text pxText;
	private Text pyText;
	private Text alphaText;
	private Text betaText;
//	private Text maxa1Text;
//	private Text mina1Text;
//	private String type;
	private boolean equalWeight=false;
	private Text NText;
	private ProgressBar bar;
	private TwoStageOutputWrapper resultPanel;

	public TwoStagePanel(CTabFolder tabFolder, CTabItem item, String type) {
//		this.type = type;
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
		if(type == "Fisher") {
			Group typeGroup = new Group(controlPanelWrapper, SWT.NONE);
			typeGroup.setLayout(new RowLayout(SWT.VERTICAL));
			typeGroup.setText("Weights of Expected Sample Size");
			Button buttonUnequal = new Button(typeGroup, SWT.RADIO);
			buttonUnequal.setText("Unequal weight");
	        Button buttonEqual = new Button(typeGroup, SWT.RADIO);
	        buttonEqual.setText("Equal weight");
	        buttonUnequal.setSelection(true);
	        buttonUnequal.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent event) {
					try {
						equalWeight = false;
					} catch (IllegalArgumentException e) {
						Widgets.Error(e);
					}
				}
			});
			
	        buttonEqual.addSelectionListener(new SelectionAdapter() {
				public void widgetSelected(SelectionEvent event) {
					try {
						equalWeight = true;
					} catch (IllegalArgumentException e) {
						Widgets.Error(e);
					}
				}
			});
		}
//		if (type == "Fisher") {
//			Widgets.newLabel(controlPanelWrapper, "Minimal Stage 1 \nCritical Value", new GridData());
//			mina1Text = Widgets.newInputVariable(controlPanelWrapper, Widgets.integerListener(), new GridData(75, 25));
//			Widgets.newLabel(controlPanelWrapper, "Maximal Stage 1 \nCritical Value", new GridData());
//			maxa1Text = Widgets.newInputVariable(controlPanelWrapper, Widgets.integerListener(), new GridData(75, 25));
//		}
		Widgets.newLabel(controlPanelWrapper, "", new GridData());
		GridData gridData = new GridData(SWT.LEFT, SWT.CENTER, true, false);
		gridData.widthHint = 85;
		gridData.heightHint = 25;
		Button btnRun = Widgets.newButton(controlPanelWrapper, "Run", SWT.PUSH, gridData);
		Widgets.newLabel(controlPanelWrapper, "", new GridData());

		Composite barComposite = new Composite(controlPanelWrapper, SWT.NONE);
		barComposite.setLayoutData(new GridData(SWT.FILL, SWT.BOTTOM, true, true));
		barComposite.setLayout(new GridLayout());
		bar = new ProgressBar(barComposite, SWT.SMOOTH | SWT.PUSH);
		bar.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		Rectangle clientArea = controlPanelWrapper.getClientArea();
		bar.setBounds(clientArea.x, clientArea.y, 100, 20);

		ScrolledComposite resultComposite = new ScrolledComposite(panel, SWT.BORDER | SWT.H_SCROLL | SWT.V_SCROLL);
		resultComposite.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 7, 1));
		resultComposite.setExpandHorizontal(true);
		resultComposite.setExpandVertical(true);
		resultPanel = new TwoStageOutputWrapper(resultComposite);

		exampleInput();
		helpPage();

		btnRun.addSelectionListener(new SelectionAdapter() {
			public void widgetSelected(SelectionEvent event) {
				try {
					btnRun.setEnabled(false);
					double px = Double.parseDouble(pxText.getText());
					double py = Double.parseDouble(pyText.getText());
					double alpha = Double.parseDouble(alphaText.getText());
					double beta = Double.parseDouble(betaText.getText());
					int N = Integer.parseInt(NText.getText());
					int[] mina1 = new int[1];
					int[] maxa1 = new int[1];
//					if (type == "Fisher") {
//						mina1[0] = Integer.parseInt(mina1Text.getText());
//						maxa1[0] = Integer.parseInt(maxa1Text.getText());
//					}
					int[] minN = new int[1];
					final int maximum = bar.getMaximum();
					new Thread() {
						@Override
						public void run() {
							try {
								long startTime = System.nanoTime();
								if (N > 500)
									throw new IllegalArgumentException(
											"Input error: Maximal Sample Limit is too large\n");
								SingleStageDesign s1;
								if(type == "Fisher") {
									s1 = new SingleStageFisher(alpha, beta, px, py, N);
								} else {
									s1 = new SingleStageBinomial(alpha, beta, px, py, N);
								}
								int singleN = s1.n;
								// Determine minimum feasible n during searching
								Stack<TwoStageFixedN> designStack = new Stack<>();
								minN[0] = Math.max(10, singleN);
								while (minN[0] > 1) {
									if (Display.getDefault().isDisposed())
										break;
									MainBoard.display.asyncExec(() -> {
										if (bar.isDisposed())
											return;
										bar.setSelection((Math.max(10, singleN) - minN[0]) * maximum / (N - Math.max(10, singleN) + 10));
									});
									System.out.format("Searching for n = %d\n", minN[0]);
									TwoStageFixedN d = null;
									if (type == "Fisher") {
										d = new FisherFixedN(alpha, beta, px, py, minN[0], mina1[0], maxa1[0], equalWeight);
									} else {
										d = new BinomialFixedN(alpha, beta, px, py, minN[0]);
									}
									if (d.feasible) {
										designStack.push(d);
									} else {
										minN[0]++;
										break;
									}
									minN[0]--;
								}
								if (minN[0] > N)
									throw new IllegalArgumentException(
											"Input error: Maximal Sample Limit is too small\n");
								// Pop out saved designs
								int nDesigns = N - minN[0] + 1;
								TwoStageFixedN[] designs = new TwoStageFixedN[nDesigns];
								int nSaved = Math.max(10, singleN) - minN[0] + 1;
								for (int i = 0; i < nSaved; i++) {
									designs[i] = designStack.pop();
								}
								// Start searching
								for (final int[] n = new int[1]; n[0] < nDesigns - nSaved; n[0]++) {
									if (Display.getDefault().isDisposed())
										break;
									Display.getDefault().asyncExec(() -> {
										if (bar.isDisposed())
											return;
										bar.setSelection((n[0] + nSaved) * maximum / nDesigns);
									});
									System.out.format("Searching for n = %d\n", n[0] + nSaved + minN[0]);
									TwoStageFixedN d = null;
									if (type == "Fisher") {
										d = new FisherFixedN(alpha, beta, px, py, n[0] + nSaved + minN[0], mina1[0],
												maxa1[0], equalWeight);
									} else {
										d = new BinomialFixedN(alpha, beta, px, py, n[0] + nSaved + minN[0]);
									}
									if (d.EN0 <= singleN) {
										designs[n[0] + nSaved] = d;
									} else {
										break;
									}
								}
								Display.getDefault().asyncExec(new Runnable() {
									public void run() {
										try {
											TwoStageDesign s2 = new TwoStageDesign(alpha, beta, px, py, minN[0],
													designs);
											setInput(s2.alpha, s2.beta, s2.px, s2.py, s2.maxN, mina1[0], maxa1[0]);
											resultPanel.Render(s2, type);
											bar.setSelection(0);
										} catch (IllegalArgumentException e) {
											Widgets.Error(e);
										} catch (NoFeasibleDesignsException e) {
											Widgets.Error(e);
										} finally {
											btnRun.setEnabled(true);
										}
									}
								});
								long endTime = System.nanoTime();
								long totalTime = endTime - startTime;
								System.out.format("Running time: %6.2fs\n", totalTime / 1000000000.0);
							} catch (IllegalArgumentException e) {
								Display.getDefault().asyncExec(() -> {
									btnRun.setEnabled(true);
									Widgets.Error(e);
								});
							}
						}
					}.start();
				} catch (Exception e) {
					btnRun.setEnabled(true);
					Widgets.Error("Input error: " + e.getMessage());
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
//		if (type == "Fisher") {
//			mina1Text.setText("");
//			maxa1Text.setText("");
//		}
		NText.setText("");
	}

	public void exampleInput() {
		setInput(0.15, 0.2, 0.4, 0.2, 60, 0, 0);
	}

	public void clearOutput() {
		resultPanel.clearOutput();
	}

	private void setInput(double alpha, double beta, double px, double py, int N, int mina1, int maxa1) {
		pxText.setText(String.format("%.2f", px));
		pyText.setText(String.format("%.2f", py));
		alphaText.setText(String.format("%.2f", alpha));
		betaText.setText(String.format("%.2f", beta));
		NText.setText(String.format("%d", N));
//		if (type == "Fisher") {
//			mina1Text.setText(String.format("%d", mina1));
//			maxa1Text.setText(String.format("%d", maxa1));
//		}
	}
}
