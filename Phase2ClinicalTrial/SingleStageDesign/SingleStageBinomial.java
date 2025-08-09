package SingleStageDesign;

/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (SingleStageDesign.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class SingleStageBinomial extends SingleStageDesign {
	public int a;

	public SingleStageBinomial(double alpha, double beta, double px, double py, int N) {
		super(alpha, beta, px, py);
		if (N <= 0 || N > 500)
			throw new IllegalArgumentException("Input error: Maximal Sample Limit out of bound\n");
		for (int n = 1; n <= N; n++) {
			a = aSearch(n, 0.5);
			double power = power(n, a, px, py);
			if (power > 1 - beta) {
				this.n = n;
				this.power = power;
				this.trueAlpha = power(n, a, py, py);
				this.feasible = true;
				break;
			}
		}
	}

	public SingleStageBinomial(double alpha, double px, double py, int n) {
		super(alpha, 0, px, py);
		a = aSearch(n, 0.5);
		double power = power(n, a, px, py);
		this.n = n;
		this.power = power;
		this.trueAlpha = power(n, a, py, py);
		this.feasible = true;
	}

	private double power(int n, int a, double px, double py) {
		DiscretePMF XPMF = Utility.BinomPMF(n, px);
		DiscretePMF YPMF = Utility.BinomPMF(n, py);
		double power = 0;
		for (int y = 0; y <= n; y++) {
			power += YPMF.PDF(y) * (1 - XPMF.CDF(y + a - 1));
		}
		return power;
	}

	private int aSearch(int n, double py) {
		DiscretePMF XPMF = Utility.BinomPMF(n, py);
		DiscretePMF YPMF = Utility.BinomPMF(n, py);
		int a;
		for (a = -n; a <= n; a++) {
			double pTypeI = 0;
			for (int y = 0; y <= n; y++) {
				pTypeI += YPMF.PDF(y) * (1 - XPMF.CDF(y + a - 1));
			}
			if (pTypeI <= alpha) {
				break;
			}
		}
		return a;
	}

	public static void main(String[] args) {
		SingleStageBinomial s1 = new SingleStageBinomial(0.15, 0.2, 0.5, 0.3, 60);
		System.out.println(s1.print());
	}

}