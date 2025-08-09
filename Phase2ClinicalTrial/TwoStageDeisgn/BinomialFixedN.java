package TwoStageDeisgn;

import SingleStageDesign.DiscretePMF;
import SingleStageDesign.Utility;

/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (TwoStageDesign.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class BinomialFixedN extends TwoStageFixedN {

	public BinomialFixedN(double alpha, double beta, double px, double py, int n, boolean trace) {
		/**
		 * Constructor Compute required sample size for a single stage randomized phase
		 * 2 trial based on Fisher exact test
		 * 
		 * @param alpha: desired type I error rate
		 * @param beta:  desired power
		 * @param px:    response probability for the experimental arm
		 * @param py:    response probability for the control arm
		 * @param n:     total number of patients in each arm
		 * @param trace: whether to trace the loop
		 */
		super(alpha, beta, px, py, n);
		this.a = -n;
		for (int n1 = 0; n1 <= n; n1++) {
			for (int a1 = n1; a1 >= -n1; a1--) {
				double PET0 = PET(n, n1, a1, py, py);
				double EN0 = n1 * PET0 + n * (1 - PET0);
				if (EN0 < this.EN0) {
					int a = aSearch(n, n1, a1, 0.5);
					double power = Beta(n, n1, a1, a, px, py);
					if (power > 1 - beta) {
						this.n1 = n1;
						this.PET0 = PET0;
						this.EN0 = EN0;
						this.WeightedEN = EN0;
						this.power = power;
						this.trueAlpha = Beta(n, n1, a1, a, py, py);
						this.PET1 = PET(n, n1, a1, px, py);
						this.feasible = true;
						this.a1 = a1;
						this.a = a;
						break;
					}
					if (trace) {
						System.out.format("n1=%d, a1=%d, a=%d, power=%6.4f, EN0=%6.4f\n", n1, a1, a, power, EN0);
					}
				}
			}

		}
	}

	public BinomialFixedN(double alpha, double beta, double px, double py, int n) {
		this(alpha, beta, px, py, n, false);
	}

	// For making plots
	public BinomialFixedN(double alpha, double px, double py, int n, int n1, int a1) {
		super(alpha, 0, px, py, n);
		this.n1 = n1;
		this.a1 = a1;
		this.a = aSearch(n, n1, a1, 0.5);
		double power = Beta(n, n1, a1, a, px, py);
		this.power = power;
		this.trueAlpha = Beta(n, n1, a1, a, py, py);
		this.PET0 = PET(n, n1, a1, py, py);
		this.EN0 = n1 * PET0 + n * (1 - PET0);
		this.WeightedEN = EN0;
	}

	public static void main(String[] args) {
		BinomialFixedN s1 = new BinomialFixedN(0.15, 0.5, 0.3, 45, 34, 3);
		System.out.println(s1.print());
	}

	public String print() {
		if (!feasible && beta != 0) {
			return "There is no feasible design given this n!\n";
		} else {
			return String.format("n = %d, n1 = %d, \ntrue alpha =%8.4f, power =%8.4f, a1 =%d, a =%d, EN0=%6.4f\n\n", n,
					n1, trueAlpha, power, a1, a, EN0);
		}
	}

	private double Beta(int n, int n1, int a1, int a, double px, double py) {
		DiscretePMF XStage1 = Utility.BinomPMF(n1, px);
		DiscretePMF YStage1 = Utility.BinomPMF(n1, py);
		DiscretePMF XStage2 = Utility.BinomPMF(n - n1, px);
		DiscretePMF YStage2 = Utility.BinomPMF(n - n1, py);
		double power = 0;
		for (int y1 = 0; y1 <= n1; y1++) {
			double probY1 = 0;
			for (int x1 = Math.max(0, y1 + a1); x1 <= n1; x1++) {
				double probStage2 = 0;
				for (int y2 = 0; y2 <= n - n1; y2++) {
					probStage2 += YStage2.PDF(y2) * (1 - XStage2.CDF(y1 + y2 + a - x1 - 1));
				}
				probY1 += XStage1.PDF(x1) * probStage2;
			}
			power += YStage1.PDF(y1) * probY1;
		}

		return power;
	}

	private int aSearch(int n, int n1, int a1, double py) {
		DiscretePMF XStage1 = Utility.BinomPMF(n1, py);
		DiscretePMF YStage1 = Utility.BinomPMF(n1, py);
		DiscretePMF XStage2 = Utility.BinomPMF(n - n1, py);
		DiscretePMF YStage2 = Utility.BinomPMF(n - n1, py);
		int a;
		double pTypeI = 0;
		for (int y1 = 0; y1 <= n1; y1++) {
			pTypeI += YStage1.getProbs()[y1] * (1 - XStage1.CDF(y1 + a1 - 1));
		}
		for (a = a1 - n + n1; a <= n; a++) {
			for (int y1 = 0; y1 <= n1; y1++) {
				for (int x1 = Math.max(0, y1 + a1); x1 <= n1; x1++) {
					for (int y2 = 0; y2 <= n - n1; y2++) {
						pTypeI -= YStage1.PDF(y1) * XStage1.PDF(x1) * YStage2.PDF(y2) * XStage2.PDF(y1 + y2 + a - x1);
					}
				}
			}
			if (pTypeI <= alpha) {
				break;
			}
		}
		return a + 1;
	}
	private double PET(int n, int n1, int a1, double px, double py) {
		DiscretePMF XStage1 = Utility.BinomPMF(n1, px);
		DiscretePMF YStage1 = Utility.BinomPMF(n1, py);
		double PET = 0;
		for (int y1 = 0; y1 <= n1; y1++) {
			PET += YStage1.getProbs()[y1] * XStage1.CDF(y1 + a1 - 1);
		}
		return PET;
	}
}
