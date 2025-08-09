package SingleStageDesign;


/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (ConitionalTest.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class FisherConditional
{
	public final int n; // number of patients in each arm
	public final int z; // total number of respondents in two arms
	public int a; // reject H0 if X-Y>=a
	public double trueAlpha; // true type I error rate
	public FisherConditional(int n, int z, double alpha) 
	{
		if(z<0 || n<0)
		{
			throw new IllegalArgumentException("SingleConditionalTest: z or n negative\n");
		}
		if(z > 2*n)
		{
			throw new IllegalArgumentException("SingleConditionalTest: z greater than 2n\n");
		}
		this.n = n;
		this.z = z;
		/**
		 * Conditional PMF under H0
		 */
		DiscretePMF PMFH0 = Utility.ConditionalPMF_Z(n, z, 1);
		/**
		 * compute a
		 */
		for(a=0; a<=z; a++)
		{
			int min_x =  (int) Math.ceil( (z+a)/2.0 ); // round up of (z+a)/2
			double trueAlpha = 1-PMFH0.CDF(min_x-1);
			if(  trueAlpha <= alpha )
			{
				this.trueAlpha = trueAlpha;
				break;
			}
		}
	}
	public static void main(String[] args)  
	{
		FisherConditional t1 = new FisherConditional(10,5,0.05);
		System.out.println(t1.a);
		t1.printPMF(1);
		System.out.println(t1.Power(1));
	}
	public double Power(double theta1)
	{
		/**
		 * Conditional PMF under H1
		 */
		DiscretePMF PMFH1 = Utility.ConditionalPMF_Z(n, z, theta1);
		int min_x =  (int) Math.ceil( (z+a)/2.0 );
		return 1-PMFH1.CDF(min_x-1);
	}
	public void printPMF(double theta1)
	{
		DiscretePMF PMF = Utility.ConditionalPMF_Z(n, z, theta1);
		PMF.printPMF();
	}
}