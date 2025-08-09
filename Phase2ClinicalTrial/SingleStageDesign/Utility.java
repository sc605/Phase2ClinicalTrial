package SingleStageDesign;

/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (Utility.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class Utility
{
	public static double logCombination(int n, int x)
	{
		/**
		 * log of comb(n,x) for easy computation
		 */
		double y=0;
		for(int i=1; i<=x; i++)
		{
			y = y + Math.log(n-i+1) - Math.log(i);
		}
		return y;
	}
	
	public static DiscretePMF ConditionalPMF_Z(int n, int z, double theta)
	{
		/**
		 * Compute the PMF vector given the number of patients in each arm,
		 * total number of respondents in two arms, and the odds ratio under H1
		 * @param n: the number of patients in each arm
		 * @param z: total number of respondents in two arms
		 * @param theta: odds ratio under H1
		 * @return PMF: a PMF object
		 */
		int min_x = Math.max(0, z-n);
		int max_x = Math.min(z,n);
		int nx = max_x - min_x + 1;
		// possible values of the random variable
		int[] values = new int[nx];
		for(int i=0; i<nx; i++)
		{
			values[i] = min_x + i;
		}
		/**
		 * For light calculation, shrink the probability during calculation,
		 * take a log of each shrunk value first and then exponentiate it
		 */
		double[] ProbXShrinked = new double[nx];
		double logShrinkValue = logCombination(n, max_x) + 
				logCombination(n, z-max_x) +
				max_x * Math.log(theta);
		for(int i=0; i<nx; i++)
		{
			int x = values[i];
			double logProbX = logCombination(n, x) +
					logCombination(n, z-x) +
					x * Math.log(theta);
			ProbXShrinked[i] = Math.exp(logProbX - logShrinkValue);
		}
		// pmf's
		double sum = 0;
		double[] probs = new double[nx];
		for(int i=0; i<nx; i++)
		{
			sum += ProbXShrinked[i];
		}
		for(int i=0; i<nx; i++)
		{
			probs[i] = ProbXShrinked[i] / sum;
		}
		return new DiscretePMF(values, probs);
	}
	
	public static double JointProb_XZ(int n, int z, int x, double px, double py) 
	{
		double qx = 1 - px;
		double qy = 1 - py;
		int min_x = Math.max(0, z - n);
		int max_x = Math.min(z, n);
		if(x >= min_x && x <= max_x) {
			double logProb = logCombination(n, x) 
					+ x * Math.log(px) + (n - x) * Math.log(qx)
					+ logCombination(n, z - x) 
					+ (z - x) * Math.log(py) + (n - z + x) * Math.log(qy);
			return Math.exp(logProb);
		} else {
			return 0;
		}
	}
	public static double MarginalProb_Z(int n, int z, double px, double py) 
	{
		/**
		 * Compute P(Z=z) where Z represents the total number of respondents
		 * 
		 * @param n:  the number of patients in each arm
		 * @param z:  an realization of Z
		 * @param px: response probability for the experimental arm
		 * @param py: response probability for the control arm
		 * @return p: P(Z=z)
		 */
		double qx = 1 - px;
		double qy = 1 - py;
		int min_x = Math.max(0, z - n);
		int max_x = Math.min(z, n);
		double p = 0;
		for (int x = min_x; x <= max_x; x++) 
		{
			double logProb = logCombination(n, x) 
					+ x * Math.log(px) + (n - x) * Math.log(qx)
					+ logCombination(n, z - x) 
					+ (z - x) * Math.log(py) + (n - z + x) * Math.log(qy);
			p += Math.exp(logProb);
		}
		return p;
	}
	public static DiscretePMF BinomPMF(int n, double p) {
		int[] values = new int[n+1];
		double[] probs = new double[n+1];
		for(int x=0; x<=n; x++) {
			values[x] = x;
			probs[x] = Math.exp(logCombination(n,x)) * Math.pow(p, x) * Math.pow(1-p, n-x);
		}
		return new DiscretePMF(values, probs);
	}
}