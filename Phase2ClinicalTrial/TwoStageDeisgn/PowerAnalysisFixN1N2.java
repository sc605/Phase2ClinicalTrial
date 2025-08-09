package TwoStageDeisgn;

import java.io.FileWriter;
import java.io.IOException;


public class PowerAnalysisFixN1N2 {
	PowerAnalysisFixN1N2(double alpha, double delta, int n1, int n2, int mina1, int maxa1) {
		int nPoints = (int) ((0.99 - delta) / 0.01);
		double[] py = new double[nPoints];
		double[] power = new double[nPoints];
		double[] trueAlpha = new double[nPoints];
		int[] a1 = new int[nPoints];
		int[] a = new int[nPoints];
		double[] maxPower = new double[nPoints];
		double[] maxTrueAlpha = new double[nPoints];
		for (int i = 0; i < nPoints; i++) {
			py[i] = 0.01 * (i + 1);
			double px = py[i] + delta;
			power[i] = 0;
			trueAlpha[i] = 0;
			TwoStageFixedN fixedN = new FisherFixedN(alpha, px, py[i], n1 + n2, n1, mina1, maxa1);
			power[i] = fixedN.power;
			trueAlpha[i] += fixedN.trueAlpha;
			a1[i] = fixedN.a1;
			BinomialFixedN maxTest = new BinomialFixedN(alpha, px, py[i], n1+n2, n1, a1[i]);
			a[i] = maxTest.a;
			maxPower[i] = maxTest.power;
			maxTrueAlpha[i] = maxTest.trueAlpha;
			System.out.format("n1=%d, py = %.2f, power = %.4f, trueAlpha = %.4f, a1 = %d, a = %d, power = %.4f, trueAlpha = %.4f\n\n", n1, py[i], power[i],
					trueAlpha[i], a1[i], a[i], maxPower[i], maxTrueAlpha[i]);
		}
		try {
			FileWriter myWriter = new FileWriter(
					String.format("delta_%.2f_alpha_%.2f_a1From%dTo%d.txt", delta, alpha, mina1, maxa1));
			for (int i = 0; i < nPoints; i++) {
				myWriter.write(String.format("%6.2f %6.4f %6.4f %d %d %6.4f %6.4f\n", py[i], power[i], trueAlpha[i], a1[i], a[i], maxPower[i], maxTrueAlpha[i]));
			}
			myWriter.close();
			System.out.println("Successfully wrote to the file.");
		} catch (IOException e) {
			System.out.println("An error occurred.");
			e.printStackTrace();
		}
	}

	public static void main(String[] args) {
		int a1min = -5;
		int a1max = 5;
		new PowerAnalysisFixN1N2(0.1, 0.15, 30, 30, a1min, a1max);
		new PowerAnalysisFixN1N2(0.15, 0.15, 30, 30, a1min, a1max);
		new PowerAnalysisFixN1N2(0.2, 0.15, 30, 30, a1min, a1max);
		new PowerAnalysisFixN1N2(0.1, 0.2, 30, 30, a1min, a1max);
		new PowerAnalysisFixN1N2(0.15, 0.2, 30, 30, a1min, a1max);
		new PowerAnalysisFixN1N2(0.2, 0.2, 30, 30, a1min, a1max);
	}
}
