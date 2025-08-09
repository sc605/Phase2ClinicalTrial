package TwoStageDeisgn;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Stack;

import SingleStageDesign.SingleStageDesign;
import SingleStageDesign.SingleStageFisher;

public class FisherTable {
	public final double[] pyVec = { 0.05, 0.05, 0.05, 0.10, 0.10, 0.15, 0.15, 0.20, 0.20, 0.25, 0.25, 0.30, 0.30, 0.35,
			0.35, 0.40, 0.40, 0.45, 0.45, 0.50, 0.50, 0.55, 0.55, 0.60, 0.60, 0.65, 0.65, 0.70, 0.70, 0.75, 0.75, 0.80,
			0.85 };
	public final double[] pxVec = { 0.15, 0.20, 0.25, 0.25, 0.30, 0.30, 0.35, 0.35, 0.40, 0.40, 0.45, 0.45, 0.50, 0.50,
			0.55, 0.55, 0.60, 0.60, 0.65, 0.65, 0.70, 0.70, 0.75, 0.75, 0.80, 0.80, 0.85, 0.85, 0.90, 0.90, 0.95, 0.95,
			0.95 };

	FisherTable(double alpha, double beta, int[] N) throws NoFeasibleDesignsException {
		try {
			System.out.format("Generating table for alpha=%.2f, beta=%.2f\n", alpha, beta);
			FileWriter myWriter = new FileWriter(String.format("FisherTable_%.2f_%.2f.txt", alpha, beta));
			for (int i = 0; i < 33; i++) {
				myWriter.write(SingleRow(alpha, beta, pxVec[i], pyVec[i], N[i]));
			}
			myWriter.close();
			System.out.println("Successfully wrote to the file.");
		} catch (IOException e) {
			System.out.println("An error occurred.");
			e.printStackTrace();
		}
	}

	public static String SingleRow(double alpha, double beta, double px, double py, int N) throws NoFeasibleDesignsException {
		System.out.format("Generating row for alpha=%.2f, beta=%.2f, px=%.2f, py=%.2f, N=%d\n", alpha, beta, px, py, N);
		SingleStageDesign s1 = new SingleStageFisher(alpha, beta, px, py, N);
		int singleN = s1.n;
		// Determine minimum feasible n during searching
		Stack<FisherFixedN> designStack = new Stack<>();
		int minN = Math.max(10, singleN);
		while (minN > 1) {
			System.out.format("Searching for n = %d\n", minN);
			FisherFixedN d = new FisherFixedN(alpha, beta, px, py, minN, 0, 0, false, true);
			if (d.feasible) {
				designStack.push(d);
			} else {
				minN++;
				break;
			}
			minN--;
		}
		if (minN > N)
			throw new IllegalArgumentException("Input error: Maximal Sample Limit is too small\n");
		// Pop out saved designs
		int nDesigns = N - minN + 1;
		FisherFixedN[] designs = new FisherFixedN[nDesigns];
		int nSaved = Math.max(10, singleN) - minN + 1;
		for (int i = 0; i < nSaved; i++) {
			designs[i] = designStack.pop();
		}
		// Start searching
		for (final int[] n = new int[1]; n[0] < nDesigns - nSaved; n[0]++) {
			System.out.format("Searching for n = %d\n", n[0] + nSaved + minN);
			FisherFixedN d = new FisherFixedN(alpha, beta, px, py, n[0] + nSaved + minN, 0, 0, false, true);
			if (d.EN0 <= singleN) {
				designs[n[0] + nSaved] = d;
			} else {
				break;
			}
		}
		TwoStageDesign s2 = new TwoStageDesign(alpha, beta, px, py, minN, designs);
		TwoStageFixedN minimax = s2.Minimax();
		TwoStageFixedN optimal = s2.Optimal();
		String s = String.format("%.2f & %.2f & "
				+ "(%d, %d) & %.4f & %.4f & %.2f & &"
				+ "(%d, %d) & %.4f & %.4f & %.2f", py, px, 
				minimax.n, minimax.n1, minimax.trueAlpha, minimax.power, minimax.WeightedEN,
				optimal.n, optimal.n1, optimal.trueAlpha, optimal.power, optimal.WeightedEN
				);
//		if(alpha != beta) {
//			TwoStageFixedN optimalEqualWeight = s2.OptimalEqualWeight();
//			s = s + String.format(" & & (%d, %d) & %.4f & %.4f & %.2f", optimalEqualWeight.n, optimalEqualWeight.n1EqualWeight, optimalEqualWeight.trueAlphaEqualWeight, 
//					optimalEqualWeight.powerEqualWeight, optimalEqualWeight.ENAverage);
//		}
		s = s + "\\\\\n";
		System.out.println(s);
		return s;
	}

	public static void main(String[] args) throws NoFeasibleDesignsException {
//		new FisherTable(0.1, 0.2, new int[] {105, 60, 40, 75, 50, 90, 60, 100, 65, 110, 70, 120, 75, 120, 75, 125, 75, 125, 75, 120, 70, 120, 70, 110, 70, 100, 60, 90, 50, 80, 50, 60, 105});
//		new FisherTable(0.1, 0.15, new int[] {120,70,50,90,60,110,70,120,75,130,80,140,85,140,90,150,90,150,90,140,90,140,80,130,75,120,70,110,60,90,50,70,120});
//		new FisherTable(0.15, 0.15, new int[] {100, 60, 40, 75, 50, 90, 60, 100, 65, 110, 70, 110, 60, 120, 75, 120, 75, 120, 70, 110, 70, 110, 70, 110, 60, 100, 60, 90, 50, 75, 50, 60, 100});
//		new FisherTable(0.2, 0.15, new int[] {90,50,50,70,50,80,50,85,55,95,60,95,65,100,65,100,65,100,65,100,60,95,60,95,60,85,60,80,50,70,50,50,90});
//		new FisherTable(0.2, 0.2, new int[] {70,50,35,50,40,65,45,70,50,80,50,80,50,90,55,90,55,90,55,85,50,80,50,80,50,75,50,65,50,55,40,50,75});
	}
}