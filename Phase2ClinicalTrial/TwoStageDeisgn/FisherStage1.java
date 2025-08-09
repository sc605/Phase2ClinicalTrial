package TwoStageDeisgn;

import SingleStageDesign.Utility;

/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (ConitionalTest.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class FisherStage1 {
	final public int n1; // number of patients in each arm in stage 1
	final public int n; // number of patients in each arm in stage 2
	final public int z1; // total number of respondents in two arms in stage 1
	final public double theta1;
	final public double px;
	final public double py;
	final public double alpha;
	final public int a1;
	final public int b1;
	public double trueAlpha; // true type I error rate
	public double power;
	public FisherStage2[] cdt2;

	public FisherStage1(int n1, int z1, int n, double alpha, double beta, double px, double py, int a1, int b1) {
		int n2 = n - n1;
		if (z1 < 0 || n1 < 0 || n2 < 0)
			throw new IllegalArgumentException("TwoStageConditionalTest: Zi or Ni negative\n");
		this.n1 = n1;
		this.n = n;
		this.z1 = z1;
		this.alpha = alpha;
		this.theta1 = px * (1 - py) / py / (1 - px);
		this.px = px;
		this.py = py;
		this.a1 = a1;
		this.b1 = b1;
		double power = 0;
		double trueAlpha = 0;
		FisherStage2[] cdt = new FisherStage2[2 * n2 + 1];
		for (int z2 = 0; z2 <= 2 * n2; z2++) {
			cdt[z2] = new FisherStage2(n1, z1, n, z2, a1, b1, alpha, px, py);
			double gz2H0 = Utility.MarginalProb_Z(n2, z2, py, py);
			double gz2H1 = Utility.MarginalProb_Z(n2, z2, px, py);
			power += gz2H1 * cdt[z2].power;
			trueAlpha += gz2H0 * cdt[z2].trueAlpha;
		}
		this.cdt2 = cdt;
		if(power >= 0) {
			this.power = power;
			this.trueAlpha = trueAlpha;
		}
	}
}