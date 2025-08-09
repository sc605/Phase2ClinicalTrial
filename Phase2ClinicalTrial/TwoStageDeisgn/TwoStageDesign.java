package TwoStageDeisgn;


/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (TwoStageDesign.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class TwoStageDesign {
	public final double px;
	public final double py;
	public final double alpha;
	public final double beta;
	public int minN;
	public int maxN;
	public TwoStageFixedN[] designs;

	public TwoStageDesign(double alpha, double beta, double px, double py, int minN, TwoStageFixedN[] designs)
			throws NoFeasibleDesignsException {
		this.alpha = alpha;
		this.beta = beta;
		this.px = px;
		this.py = py;
		this.minN = minN;
		if (designs.length == 0)
			throw new NoFeasibleDesignsException();
		int N = 0;
		for (int i = 0; i < designs.length; i++) {
			if (designs[i] != null) {
				N++;
			} else {
				break;
			}
		}
		this.maxN = minN + N - 1;
		this.designs = new TwoStageFixedN[N];
		for (int i = 0; i < N; i++) {
			this.designs[i] = designs[i];
		}
	}


	public int[] admissibleN() throws NoFeasibleDesignsException {
		// find a convex hull
		boolean[] admissible = new boolean[maxN - minN + 1];
		int optimalN = optimalN();
		int minimaxN = minimaxN();
		admissible[optimalN-minN] = true;
		admissible[minimaxN-minN] = true;
		int curN = minimaxN;
		while(curN < optimalN) {
			int nextN = optimalN;
			double minSlope = (designs[nextN-minN].WeightedEN - designs[curN-minN].WeightedEN)/(nextN-curN);
			for(int i = curN+1; i < optimalN; i++) {
				double slope = (designs[i-minN].WeightedEN - designs[curN-minN].WeightedEN)/(i-curN);
				if(slope < minSlope) {
					minSlope = slope;
					nextN = i;
				}
			}
			if(nextN < optimalN) {
				admissible[nextN-minN] = true;
			}
			curN = nextN;
		}
		// get the admissible n's
		int nAdmissible = 0;
		for(int i = minimaxN; i <= optimalN; i++) {
			if(admissible[i-minN]) {
				nAdmissible++;
			}
		}
		int[] admissibleN = new int[nAdmissible];
		int i = 0;
		for(int j = minimaxN; j <= optimalN; j++) {
			if(admissible[j-minN]) {
				admissibleN[i++] = j;
			}
		}
		return admissibleN;
	}


	public int minimaxN() throws NoFeasibleDesignsException {
		for (int n = minN; n <= maxN; n++) {
			if (designs[n - minN].feasible) {
				return n;
			}
		}
		throw new NoFeasibleDesignsException();
	}

	public int optimalN() throws NoFeasibleDesignsException {
		int optimalN = 0;
		double minWeightedEN = maxN + 1;
		for (int n = minN; n <= maxN; n++) {
			TwoStageFixedN design = designs[n - minN];
			if (design.feasible && design.WeightedEN < minWeightedEN) {
				optimalN = n;
				minWeightedEN = design.WeightedEN;
			}
		}
		if (optimalN == 0)
			throw new NoFeasibleDesignsException();
		return optimalN;
	}
	
//	public int optimalNEqualWeight() throws NoFeasibleDesignsException {
//		int optimalN = 0;
//		double ENAverage = maxN + 1;
//		for (int n = minN; n <= maxN; n++) {
//			TwoStageFixedN design = designs[n - minN];
//			if (design.feasibleEqualWeight && design.ENAverage < ENAverage) {
//				optimalN = n;
//				ENAverage = design.ENAverage;
//			}
//		}
//		if (optimalN == 0)
//			throw new NoFeasibleDesignsException();
//		return optimalN;
//	}

	public TwoStageFixedN Minimax() throws NoFeasibleDesignsException {
		return designs[minimaxN() - minN];
	}

	public String printMinimax() throws NoFeasibleDesignsException {
		TwoStageFixedN minimax = Minimax();
		return "Minimax design: \n" + minimax.print();
	}

	public TwoStageFixedN Optimal() throws NoFeasibleDesignsException {
		return designs[optimalN() - minN];
	}
	
//	public TwoStageFixedN OptimalEqualWeight() throws NoFeasibleDesignsException {
//		return designs[optimalNEqualWeight() - minN];
//	}

	public String printOptimal() throws NoFeasibleDesignsException {
		TwoStageFixedN optimal = Optimal();
		return "Optimal design: \n" + optimal.print();
	}
}