package SingleStageDesign;


/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (SingleStageDesign.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class SingleStageDesign 
{
	public final double alpha;
	public final double beta;
	public final double px;
	public final double py;
	public final double theta;
	public int n; // required sample size in each arm
	public double trueAlpha;
	public double power;
	public boolean feasible;
	public SingleStageDesign(double alpha, double beta, double px, double py)  
	{
		/**
		 * Constructor Compute required sample size for a single stage randomized phase
		 * 2 trial based on Fisher exact test
		 * 
		 * @param alpha: desired type I error rate
		 * @param beta:  desired power
		 * @param px:    response probability for the experimental arm
		 * @param py:    response probability for the control arm
		 * @param N: limit of feasible sample sizes
		 */
		if(alpha > 1 || alpha <0) throw new IllegalArgumentException("Input error: Alpha out of bound\n");
		if(beta > 1 || beta <0) throw new IllegalArgumentException("Input error: Beta out of bound\n");
		if(px >= 1 || px <=0) throw new IllegalArgumentException("Input error: Good Response Rate out of bound\n");
		if(py >= 1 || py <=0) throw new IllegalArgumentException("Input error: Bad Response Rate out of bound\n");
		this.alpha = alpha;
		this.beta = beta;
		this.px = px;
		this.py = py;
		this.theta = px * (1 - py) / py / (1 - px);
	}


	public String print()
	{
		String s = String.format("Input:\n"
				+ "  px =%6.3f\n  py =%6.3f\n"
				+ "  alpha =%6.3f\n  beta =%6.3f\n\n",
				px, py, alpha, beta) 
				+ String.format("Results:\n"
						+ "  theta =%6.3f\n  Optimal n = %d\n"
						+ "  true alpha =%8.4f\n  power =%8.4f\n\n", 
				theta, n, trueAlpha, power);
		if(!feasible) {
			s = s + "  Warning: Sample size reaches the limit during searching\n";
		}
		return s;
	}
}