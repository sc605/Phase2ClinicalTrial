package TwoStageDeisgn;

import SingleStageDesign.DiscretePMF;
import SingleStageDesign.Utility;

/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (ConitionalTest.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class FisherStage2 {
	final public int n1; // number of patients in each arm in stage 1
	final public int n; // number of patients in each arm in stage 2
	final public int z1; // total number of respondents in two arms in stage 1
	final public int z2; // total number of respondents in two arms in stage 2
	final public int a1; // Rejection bound in stage 1
	final public int b1;
	final public double theta1;
	final public double alpha;
	public int a; // reject H0 in stage 2 if X-Y>=a
	public double trueAlpha; // true type I error rate
	public double power;

	public FisherStage2(int n1, int z1, int n, int z2, int a1, int b1, double alpha, double px, double py) {
		int n2 = n - n1;
		if (z1 < 0 || n1 < 0 || z2 < 0 || n2 < 0)
			throw new IllegalArgumentException("TwoStageConditionalTest: Zi or Ni negative\n");
		if (z1 > 2 * n1 || z2 > 2 * n2)
			throw new IllegalArgumentException("TwoStageConditionalTest: Zi greater than Ni\n");
		this.n1 = n1;
		this.n = n;
		this.z1 = z1;
		this.z2 = z2;
		this.alpha = alpha;
		this.a1 = a1;
		this.b1 = b1;
		this.theta1 = px * (1 - py) / py / (1 - px);
		/**
		 * Conditional PMF's under H0
		 */
		DiscretePMF PMFH0Stage1 = Utility.ConditionalPMF_Z(n1, z1, 1);
		DiscretePMF PMFH0Stage2 = Utility.ConditionalPMF_Z(n2, z2, 1);
		DiscretePMF PMFH1Stage1 = Utility.ConditionalPMF_Z(n1, z1, theta1);
		DiscretePMF PMFH1Stage2 = Utility.ConditionalPMF_Z(n2, z2, theta1);
		int minX1ToStage2 = Math.max(Math.max(0, z1 - n1), (int) Math.ceil((z1 + a1 + 1) / 2.0));
		int maxX1ToStage2 = Math.min(Math.min(z1, n1), (int) Math.floor((z1 + b1 - 1) / 2.0));
		/**
		 * compute a
		 */
		this.a = a1 - z2;
		this.trueAlpha = 1 - PMFH0Stage1.CDF(minX1ToStage2 - 1);
		this.power = 1 - PMFH1Stage1.CDF(minX1ToStage2 - 1);
		while (trueAlpha > alpha && a <= z1 + z2) {
			a += 1;
			for (int x1 = minX1ToStage2; x1 <= maxX1ToStage2; x1++) {
				if ((z1 + z2 + a) % 2 == 1) {
					int min_x2 = (int) Math.ceil((z1 + z2 + a) / 2.0) - x1;
					if (min_x2 > Math.max(0, z2 - n2)) {
						trueAlpha -= PMFH0Stage1.PDF(x1) * PMFH0Stage2.PDF(min_x2 - 1);
						power -= PMFH1Stage1.PDF(x1) * PMFH1Stage2.PDF(min_x2 - 1);
					}
				}
			}
		}
	}

	public static void main(String[] args) {
		FisherStage2 t1 = new FisherStage2(18, 22, 46, 56, 0, 3, 0.15, 0.3, 0.2);
		t1.printPMF(1);
		t1.printPMF(4);
		t1.print();
		// 03/24/2023
		FisherStage2 t2 = new FisherStage2(27, 9, 45, 8, 0, 5, 0.15, 0.4, 0.2);
		t2.printPMF(1);
		t2.print();
	}

	public void print() {
		System.out.format("n=%d, n1=%d, z1=%d, z2=%d, Input alpha =%5.2f\n", n, n1, z1, z2, alpha);
		System.out.format("a=%d, a1=%d, alpha =%8.4f, power=%8.4f\n\n", a, a1, trueAlpha, power);
	}

	public void printPMF(double theta1) {
		System.out.println("PMF under H0 in stage 1:");
		DiscretePMF PMF = Utility.ConditionalPMF_Z(n1, z1, theta1);
		PMF.printPMF();
		System.out.println("PMF under H0 in stage 2:");
		PMF = Utility.ConditionalPMF_Z(n - n1, z2, theta1);
		PMF.printPMF();
	}

}