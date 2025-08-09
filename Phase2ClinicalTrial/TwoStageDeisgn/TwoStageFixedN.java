package TwoStageDeisgn;


/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (TwoStageDesign.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class TwoStageFixedN {
	public final int n;
	public final double px;
	public final double py;
	public final double alpha;
	public final double beta;
	public int n1;
	public int a1;
	public int b1;
	public int a;
	public double PET0;
	public double PET1;
	public double EN0;
	public double EN1;
	public double WeightedEN;
	public boolean feasible; // whether there is a feasible design given this n
	public double power;
	public double trueAlpha;
//	public int n1EqualWeight;
//	public int a1EqualWeight;
//	public int b1EqualWeight;
//	public int aEqualWeight;
//	public double PET0EqualWeight;
//	public double PET1EqualWeight;
//	public double EN0EqualWeight;
//	public double EN1EqualWeight;
//	public double ENAverage;
//	public boolean feasibleEqualWeight; // whether there is a feasible design given this n
//	public double powerEqualWeight;
//	public double trueAlphaEqualWeight;

	public TwoStageFixedN(double alpha, double beta, double px, double py, int n) {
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
		this.n = n;
		this.px = px;
		this.py = py;
		this.alpha = alpha;
		this.beta = beta;
		this.EN0 = n;
	}

	public String print() {
		if (!feasible && beta!=0) {
			return "There is no feasible design given this n!\n";
		} else {
			return String.format(
					"n = %d, n1 = %d, \ntrue alpha =%8.4f, power =%8.4f, " + "WeightedEN =%6.2f, a1=%d\n\n",
					 n, n1, trueAlpha, power, WeightedEN, a1);
		}
	}
}
