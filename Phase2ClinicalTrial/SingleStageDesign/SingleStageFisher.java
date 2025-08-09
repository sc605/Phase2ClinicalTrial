package SingleStageDesign;

/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (SingleStageDesign.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class SingleStageFisher extends SingleStageDesign {
	public FisherConditional[] cdt;

	public SingleStageFisher(double alpha, double beta, double px, double py, int N) {
		super(alpha, beta, px, py);
		if (N <= 0 || N > 500)
			throw new IllegalArgumentException("Input error: Maximal Sample Limit out of bound\n");
		for (int n = 1; n <= N; n++) {
			FisherConditional[] cdt = new FisherConditional[2 * n + 1];
			double power = 0;
			double trueAlpha = 0;
			for (int z = 0; z <= 2 * n; z++) {
				cdt[z] = new FisherConditional(n, z, alpha);
				power += Utility.MarginalProb_Z(n, z, px, py) * cdt[z].Power(theta);
				trueAlpha += Utility.MarginalProb_Z(n, z, py, py) * cdt[z].trueAlpha;
			}
			if (power >= 1 - beta) {
				this.cdt = cdt;
				this.n = n;
				this.power = power;
				this.trueAlpha = trueAlpha;
				this.feasible = true;
				break;
			}
		}
		if(!feasible) 
			throw new IllegalArgumentException("Optimal design not found: try larger N!\n");
	}

	public SingleStageFisher(double alpha, double px, double py, int n) {
		super(alpha, 0, px, py);
		this.cdt = new FisherConditional[2 * n + 1];
		double marginalPower = 0;
		double marginalAlpha = 0;
		for (int z = 0; z <= 2 * n; z++) {
			cdt[z] = new FisherConditional(n, z, alpha);
			marginalPower += Utility.MarginalProb_Z(n, z, px, py) * cdt[z].Power(theta);
			marginalAlpha += Utility.MarginalProb_Z(n, z, py, py) * cdt[z].trueAlpha;
		}
		this.n = n;
		this.power = marginalPower;
		this.trueAlpha = marginalAlpha;
		this.feasible = true;
	}

	public static void main(String[] args) {
		SingleStageFisher s1 = new SingleStageFisher(0.15, 0.2, 0.4, 0.2, 80);
		System.out.println(s1.print());
		s1 = new SingleStageFisher(0.15, 0.2, 0.25, 0.05, 100);
		System.out.println(s1.printRejectionBounds());
		System.out.println(s1.print());
		s1 = new SingleStageFisher(0.15, 0.2, 0.3, 0.1, 100);
		System.out.println(s1.print());
		s1 = new SingleStageFisher(0.15, 0.2, 0.3, 0.1, 20);
		System.out.println(s1.print());
		System.out.println(s1.cdt[4].a);
	}

	/**
	 * Rejection bound as a function of Z, where Z represents the total number of
	 * respondents
	 */

	public String printRejectionBounds(int n, double alpha) {
		try {
			int[] a = new int[2 * n + 1];
			for (int z = 0; z <= 2 * n; z++) {
				a[z] = cdt[z].a;
			}
			String s = String.format("Conditional rejection bounds for n = %d, alpha=%6.3f\n", n, alpha);
			s = s + String.format("%5s%5s\n", "Z=     ", "a=  ");
			for (int i = 0; i <= 2 * n; i++) {
				s = s + String.format("  %5d   %5d\n", i, a[i]);
			}
			return s;
		} catch (IllegalArgumentException e) {
			return e.getMessage();
		}

	}

	public String printRejectionBounds() {
		return printRejectionBounds(n, alpha);
	}
}