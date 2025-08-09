package App;

import org.eclipse.nebula.widgets.nattable.painter.cell.GraphicsUtils;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.Font;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Listener;

import TwoStageDeisgn.NoFeasibleDesignsException;
import TwoStageDeisgn.TwoStageDesign;
import TwoStageDeisgn.TwoStageFixedN;

public class InteractivePlot {
	private int xMin;
	private int xMax;
	private int yMin;
	private int yMax;
	private int xMinCoor;
	private int xMaxCoor;
	private int yMinCoor;
	private int yMaxCoor;
	private int n;
	private double[] x;
	private double[] y;
	private TwoStageDesign s2;
	private Image image;

	public InteractivePlot(TwoStageDesign s2) throws NoFeasibleDesignsException {
		this.s2 = s2;
		xMin = s2.minimaxN() - 1;
		xMax = s2.maxN + 1;
		n = xMax - xMin - 1; // number of designs
		x = new double[n];
		y = new double[n];
		TwoStageFixedN[] designs = s2.designs;
		double yminFloat = xMax + 100;
		double ymaxFloat = 0;
		for (int i = 0; i < n; i++) {
			x[i] = s2.minimaxN() + i;
			TwoStageFixedN d = designs[s2.minimaxN() + i - s2.minN];
			y[i] = d.WeightedEN;
			if (y[i] < yminFloat)
				yminFloat = y[i];
			if (y[i] > ymaxFloat)
				ymaxFloat = y[i];
		}
		yMin = (int) Math.floor(yminFloat - 0.5);
		yMax = (int) Math.ceil(ymaxFloat + 0.5);
	}

	public void draw(Canvas graph, int[] nChosen, TwoStageOutputTable tableFixN) {
		if (graph.getChildren().length > 0) {
			graph.getChildren()[0].dispose();
		}
		graph.addListener(SWT.Paint, e -> {
			Rectangle clientArea = graph.getClientArea();
			xMinCoor = (int) (clientArea.x + 100);
			xMaxCoor = (int) (clientArea.x + clientArea.width - 40);
			yMinCoor = (int) (clientArea.y + 55);
			yMaxCoor = (int) (clientArea.y + clientArea.height - 100);
			int xUnitDis = (xMaxCoor - xMinCoor) / (n + 1);
			xMaxCoor = xMinCoor + xUnitDis * (n+1);
			int nY = yMax - yMin - 1;
			int yUnitDis = (yMaxCoor - yMinCoor) / (nY + 1);
			yMaxCoor = yMinCoor + yUnitDis * (nY+1);
			image = new Image(Display.getCurrent(), clientArea.width, clientArea.height);
			GC gc = new GC(image);
			drawFrame(gc);
			drawTrace(gc, x, y);
			try {
				drawPoint(gc, s2.optimalN(), s2.Optimal().WeightedEN, new Color(Display.getCurrent(), 0, 0, 255), 7, "Optimal",
						10);
				drawPoint(gc, s2.minimaxN(), s2.Minimax().WeightedEN, new Color(Display.getCurrent(), 255, 0, 0), 7, "Minimax",
						-25);
				e.gc.drawImage(image, 0, 0);
			} catch (NoFeasibleDesignsException e1) {
				Widgets.Error(e1);
			} finally {
				gc.dispose();
			}
		});

		Listener mouseReader = event -> {
			if (event.x >= xMinCoor && event.x <= xMaxCoor && event.y >= yMinCoor && event.y <= yMaxCoor) {
				if (n < 1)
					return;
				double[] distance = new double[n];
				for (int i = 0; i < n; i++) {
					distance[i] = Math.sqrt(
							Math.pow(event.x - xValueToCoor(x[i]), 2) + Math.pow(event.y - yValueToCoor(y[i]), 2));
				}
				double minD = 10000;
				int closestX = 0;
				for (int i = 0; i < n; i++) {
					if (distance[i] < minD) {
						minD = distance[i];
						closestX = (int) x[i];
					}
				}
				if (minD < 30) {
//					nText.setText(String.format("%d", (int) closestX));
					nChosen[0] = (int) closestX;
					TwoStageFixedN designN = s2.designs[closestX - s2.minN];
					tableFixN.makeTable(designN);
				}
			}
		};
		graph.addListener(SWT.MouseDown, mouseReader);
	}

	public void showAdmissable(Canvas graph) {
		if (image != null) {
			graph.addListener(SWT.Paint, e -> {
				GC gc = new GC(image);
				try {
					int[] admissibleN = s2.admissibleN();
					for(int i = 1; i < admissibleN.length-1; i++) {
						drawPoint(gc, admissibleN[i], y[admissibleN[i]-s2.minimaxN()], 
								new Color(Display.getCurrent(), 0, 255, 0), 7,
								"Admissible", 10);
					}
				} catch (NoFeasibleDesignsException e1) {
					Widgets.Error(e1);
				} finally {
					gc.dispose();
				}
				e.gc.drawImage(image, 0, 0);
			});
			graph.redraw();
		}
	}

	private int xValueToCoor(double x) {
		return (xMinCoor + (int) ((x - xMin) /(xMax-xMin) * (xMaxCoor-xMinCoor)));
	}

	private int yValueToCoor(double y) {
		return (yMaxCoor - (int) ((y - yMin) /(yMax-yMin) * (yMaxCoor-yMinCoor)));
	}

	private void drawFrame(GC gc) {
		gc.setFont(Display.getCurrent().getSystemFont());
		gc.setLineWidth(3);
		gc.drawRectangle(xMinCoor, yMinCoor, xMaxCoor - xMinCoor, yMaxCoor - yMinCoor);
		gc.setLineWidth(1);
		for (int i = xMin+1; i < xMax; i++) {
			gc.drawLine( xValueToCoor(i), yMaxCoor, xValueToCoor(i), yMaxCoor - 10);
			if ((i % 5) == 0) {
				drawDashLine(gc, xValueToCoor(i), yMaxCoor-10, xValueToCoor(i), yMinCoor);
			}
			gc.drawText(String.format("%d", i), xValueToCoor(i) - 10, yMaxCoor + 5, true);
		}
		for (int i = yMin+1; i < yMax; i++) {
			gc.drawLine(xMinCoor, yValueToCoor(i), xMinCoor + 10, yValueToCoor(i));
			if ((i % 5) == 0) {
				drawDashLine(gc, xMinCoor+10, yValueToCoor(i), xMaxCoor, yValueToCoor(i));
			}
			gc.drawText(String.format("%d", i), xMinCoor - 25, yValueToCoor(i) - 15, true);
		}
		Font titleFont = new Font(Display.getCurrent(), "Monospaced", 15, SWT.BOLD);
		Font xyLabelFont = new Font(Display.getCurrent(), "Monospaced", 12, SWT.NONE);
		drawText(gc, (int) ((xMinCoor + xMaxCoor) / 2), yMinCoor - 50, "Randomized Two-stage Phase II Designs", titleFont);
		drawText(gc, (int) ((xMinCoor + xMaxCoor) / 2), yMaxCoor + 40, "Maximal sample size", xyLabelFont);
		drawVerticalText(gc, xMinCoor - 70, (int) ((yMinCoor + yMaxCoor) / 2), "Expected sample size under H0",
				xyLabelFont);
		titleFont.dispose();
		xyLabelFont.dispose();
	}

	private void drawText(GC gc, int x, int y, String text) {
		int length = gc.textExtent(text).x;
		gc.drawText(text, x - (int) (length / 2), y, true);
	}

	private void drawText(GC gc, int x, int y, String text, Font font) {
		gc.setFont(font);
		drawText(gc, x, y, text);
		gc.setFont(Display.getCurrent().getSystemFont());
	}

	private void drawVerticalText(GC gc, int x, int y, String text, Font font) {
		gc.setFont(font);
		int length = gc.textExtent(text).x;
		GraphicsUtils.drawVerticalText(text, x, (int) (y - (int) (length / 2)), false, false, false, gc, SWT.UP);
		gc.setFont(Display.getCurrent().getSystemFont());
	}

	private void drawTrace(GC gc, double[] x, double[] y) {
		gc.setLineWidth(2);
		for (int i = 0; i < x.length - 1; i++) {
			gc.drawLine(xValueToCoor(x[i]), yValueToCoor(y[i]), xValueToCoor(x[i + 1]), yValueToCoor(y[i + 1]));
			gc.drawOval(xValueToCoor(x[i]) - 7, yValueToCoor(y[i]) - 7, 14, 14);
		}
		gc.drawOval(xValueToCoor(x[x.length - 1]) - 7, yValueToCoor(y[x.length - 1]) - 7, 14, 14);
	}

	private void drawPoint(GC gc, double x, double y, Color color, int radius) {
		Color bColor = gc.getBackground();
		gc.setBackground(color);
		gc.setAlpha(200);
		gc.fillOval(xValueToCoor(x) - radius, yValueToCoor(y) - radius, 2 * radius, 2 * radius);
		gc.setBackground(bColor);
		gc.setAlpha(255);
		bColor.dispose();
	}

	private void drawPoint(GC gc, double x, double y, Color color, int radius, String text, int vjust) {
		Color fColor = gc.getForeground();
		gc.setForeground(color);
		drawPoint(gc, x, y, color, radius);
		drawText(gc, xValueToCoor(x), yValueToCoor(y) + vjust, text);
		gc.setForeground(fColor);
		fColor.dispose();
	}

	private void drawDashLine(GC gc, int x1, int y1, int x2, int y2) {
		gc.setLineStyle(SWT.LINE_DASH);
		gc.drawLine(x1, y1, x2, y2);
		gc.setLineStyle(SWT.LINE_SOLID);
	}
}
