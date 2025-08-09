package TwoStageDeisgn;

import SingleStageDesign.Utility;

/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (TwoStageDesign.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class FisherFixedN extends TwoStageFixedN {
	public final double theta1;
	public final int mina1;
	public final int maxa1;
	public FisherStage1[] cdt1;
//	public FisherStage1[] cdt1EqualWeight;

	public FisherFixedN(double alpha, double beta, double px, double py, int n, int mina1, int maxa1, boolean trace,
			boolean equalWeight) {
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
		this.theta1 = px * (1 - py) / py / (1 - px);
		this.maxa1 = maxa1;
		this.mina1 = mina1;
		this.feasible = false;
		this.WeightedEN = n;
//		this.feasibleEqualWeight = false;
//		this.ENAverage = n;
		for (int a1 = maxa1; a1 >= mina1; a1--) {
			for (int n1 = Math.abs(a1); n1 <= n; n1++) {
				int b1 = (int) Math.floor(n1 * (px - py));
				double power = 0;
				double trueAlpha = 0;
				double PEA0 = 0;
				double PEA1 = 0;
				for (int z1 = 0; z1 <= 2 * n1; z1++) {
					int maxX1ToStage2 = Math.min(Math.min(z1, n1), (int) Math.floor((z1 + b1) / 2.0));
					for (int x = maxX1ToStage2 + 1; x <= Math.min(z1, n1); x++) {
						PEA0 += Utility.JointProb_XZ(n1, z1, x, py, py);
						PEA1 += Utility.JointProb_XZ(n1, z1, x, px, py);
					}
				}
				if (PEA0 > alpha) {
					if (trace) {
						System.out.format("skip n1 = %d, a1=%d, b1=%d because P(X1-Y1>b1|H0)=%6.4f> alpha\n", n1, a1,
								b1, PEA0);
					}
					continue;
				}
				double PER0 = 0;
				double PER1 = 0;
				for (int z1 = 0; z1 <= 2 * n1; z1++) {
					int minX1ToStage2 = Math.max(Math.max(0, z1 - n1), (int) Math.ceil((z1 + a1) / 2.0));
					for (int x = Math.max(0, z1 - n1); x <= minX1ToStage2 - 1; x++) {
						PER0 += Utility.JointProb_XZ(n1, z1, x, py, py);
						PER1 += Utility.JointProb_XZ(n1, z1, x, px, py);
					}
				}
				if (PER1 > beta) {
					if (trace) {
						System.out.format("skip n1 = %d, a1=%d, b1=%d because P(X1-Y1<a1|H1)=%6.4f> beta\n", n1, a1, b1,
								PER1);
					}
					continue;
				}
				double PET0 = PEA0 + PER0;
				double PET1 = PEA1 + PER1;
				double EN0 = n1 * PET0 + n * (1 - PET0);
				double EN1 = n1 * PET1 + n * (1 - PET1);
				double WeightedEN;
				if(equalWeight) {
					WeightedEN = EN0;
				} else {
					WeightedEN = (EN0 * beta + EN1 * alpha) / (alpha + beta);
				}
//				if (equalWeight) {
//					double ENAverage = (EN0 + EN1) / 2;
//					if (WeightedEN <= this.WeightedEN || ENAverage <= this.ENAverage) {
//						FisherStage1[] cdt = new FisherStage1[2 * n1 + 1];
//						for (int z1 = 0; z1 <= 2 * n1; z1++) {
//							cdt[z1] = new FisherStage1(n1, z1, n, alpha, beta, px, py, a1, b1);
//							double gz1H0 = Utility.MarginalProb_Z(n1, z1, py, py);
//							double gz1H1 = Utility.MarginalProb_Z(n1, z1, px, py);
//							power += gz1H1 * cdt[z1].power;
//							trueAlpha += gz1H0 * cdt[z1].trueAlpha;
//						}
//						if (trace) {
//							System.out.format(
//									"n1=%d, trueAlpha=%6.4f, power =%6.4f, WeightedEN=%6.4f, ENAverage=%6.4f, a1=%d, b1=%d\n\n", n1,
//									trueAlpha, power, WeightedEN, ENAverage, a1, b1);
//						}
//						if (power >= 1 - beta && WeightedEN <= this.WeightedEN) {
//							this.feasible = true;
//							this.WeightedEN = WeightedEN;
//							this.n1 = n1;
//							this.power = power;
//							this.trueAlpha = trueAlpha;
//							this.EN0 = EN0;
//							this.EN1 = EN1;
//							this.a1 = a1;
//							this.b1 = b1;
//							this.PET0 = PET0;
//							this.PET1 = PET1;
//							this.cdt1 = cdt;
//						}
//						if (power >= 1 - beta && ENAverage <= this.ENAverage) {
//							this.feasibleEqualWeight = true;
//							this.ENAverage = ENAverage;
//							this.n1EqualWeight = n1;
//							this.powerEqualWeight = power;
//							this.trueAlphaEqualWeight = trueAlpha;
//							this.EN0EqualWeight = EN0;
//							this.EN1EqualWeight = EN1;
//							this.a1EqualWeight = a1;
//							this.b1EqualWeight = b1;
//							this.PET0EqualWeight = PET0;
//							this.PET1EqualWeight = PET1;
//							this.cdt1EqualWeight = cdt;
//						}
//					} else {
//						if (trace) {
//							System.out.format("skip n1 = %d, a1=%d, b1=%d\n", n1, a1, b1);
//						}
//					}
//				} 
				if (WeightedEN <= this.WeightedEN) { // skip this n1 if WeightedEN is too large
					FisherStage1[] cdt = new FisherStage1[2 * n1 + 1];
					for (int z1 = 0; z1 <= 2 * n1; z1++) {
						cdt[z1] = new FisherStage1(n1, z1, n, alpha, beta, px, py, a1, b1);
						double gz1H0 = Utility.MarginalProb_Z(n1, z1, py, py);
						double gz1H1 = Utility.MarginalProb_Z(n1, z1, px, py);
						power += gz1H1 * cdt[z1].power;
						trueAlpha += gz1H0 * cdt[z1].trueAlpha;
					}
					if (trace) {
						System.out.format("n1=%d, trueAlpha=%6.4f, power =%6.4f, WeightedEN=%6.4f, a1=%d, b1=%d, B=%6.4f\n\n",
								n1, trueAlpha, power, WeightedEN, a1, b1, 1-PER1);
					}
					if (power >= 1 - beta && WeightedEN <= this.WeightedEN) {
						this.feasible = true;
						this.WeightedEN = WeightedEN;
						this.n1 = n1;
						this.power = power;
						this.trueAlpha = trueAlpha;
						this.EN0 = EN0;
						this.EN1 = EN1;
						this.a1 = a1;
						this.b1 = b1;
						this.PET0 = PET0;
						this.PET1 = PET1;
						this.cdt1 = cdt;
					}
				} else {
					if (trace) {
						System.out.format("skip n1 = %d, a1=%d, b1=%d\n", n1, a1, b1);
					}
				}
			}
		}
	}

	public FisherFixedN(double alpha, double beta, double px, double py, int n, int mina1, int maxa1, boolean equalWeight) {
		this(alpha, beta, px, py, n, mina1, maxa1, false, equalWeight);
	}

	public FisherFixedN(double alpha, double beta, double px, double py, int n, int mina1, int maxa1) {
		this(alpha, beta, px, py, n, mina1, maxa1, false);
	}

	// For making plots
	public FisherFixedN(double alpha, double px, double py, int n, int n1, int mina1, int maxa1) {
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
		super(alpha, 0, px, py, n);
		this.theta1 = px * (1 - py) / py / (1 - px);
		this.maxa1 = maxa1;
		this.mina1 = mina1;
		int b1 = (int) (Math.floor(n * (px - py)));
		for (int a1 = maxa1; a1 >= mina1; a1--) {
			double power = 0;
			double trueAlpha = 0;
			FisherStage1[] cdt = new FisherStage1[2 * n1 + 1];
			for (int z1 = 0; z1 <= 2 * n1; z1++) {
				cdt[z1] = new FisherStage1(n1, z1, n, alpha, beta, px, py, a1, b1);
				double gz1H0 = Utility.MarginalProb_Z(n1, z1, py, py);
				double gz1H1 = Utility.MarginalProb_Z(n1, z1, px, py);
				power += gz1H1 * cdt[z1].power;
				trueAlpha += gz1H0 * cdt[z1].trueAlpha;
			}
			if (power >= this.power) {
				this.power = power;
				this.trueAlpha = trueAlpha;
				this.a1 = a1;
			}
		}
	}


	public static void main(String[] args) {
		long startTime = System.nanoTime();
		FisherFixedN s1 = new FisherFixedN(0.1, 0.2, 0.5, 0.3, 63, 0, 0, true, false);
		long endTime = System.nanoTime();
		long totalTime = endTime - startTime;
		System.out.format("Running time: %6.2fs\n", totalTime / 1000000000.0);
		System.out.println(s1.print());
	}

	public int SecondStageRejectionBound(int z1, int z2) {
		return cdt1[z1].cdt2[z2].a;
	}

}
