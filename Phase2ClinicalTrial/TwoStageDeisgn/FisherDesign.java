package TwoStageDeisgn;

import java.util.Stack;
import SingleStageDesign.SingleStageDesign;
import SingleStageDesign.SingleStageFisher;

/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (TwoStageDesign.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class FisherDesign extends TwoStageDesign {

	public FisherDesign(double alpha, double beta, double px, double py, int minN, FisherFixedN[] designs)
			throws NoFeasibleDesignsException {
		super(alpha, beta, px, py, minN, designs);
	}

	public static FisherDesign helper(double alpha, double beta, double px, double py, int N, boolean equalWeight) throws NoFeasibleDesignsException {
		SingleStageDesign s1 = new SingleStageFisher(alpha, beta, px, py, N);
		int singleN = s1.n;
		// Determine minimum feasible n during searching
		Stack<FisherFixedN> designStack = new Stack<>();
		int minN = Math.max(10, singleN);
		while (minN > 1) {
			System.out.format("Searching for n = %d\n", minN);
			FisherFixedN d = new FisherFixedN(alpha, beta, px, py, minN, 0, 0, equalWeight);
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
			FisherFixedN d = new FisherFixedN(alpha, beta, px, py, n[0] + nSaved + minN, 0, 0, equalWeight);
			if (d.EN0 <= singleN) {
				designs[n[0] + nSaved] = d;
			} else {
				System.out.format("break!  %d", n[0] + nSaved + minN);
				break;
			}
		}
		return new FisherDesign(alpha, beta, px, py, minN, designs);
	}
}
