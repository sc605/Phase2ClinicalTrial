package SingleStageDesign;

/////////////////////////////////////////////////////////////////////////////
// BIOS 907 Term Project
// FILE: (PMF.java)
//
// Author1: (Shiwei Cao, sc605@duke.edu)
//
//////////////////////////// 80 columns wide //////////////////////////////////
//
public class DiscretePMF
{
	private int[] values;
	private double[] probs;
	private double[] cumProbs;
	private int nx;
	private int minN;
	public DiscretePMF(int[] values, double[] probs)
	{
		if(values.length != probs.length)
		{
			System.out.println("The lengths of values and probs are different!");
			System.exit(0);
		}
		this.nx = values.length;
		this.minN = values[0];
		this.values = values;
		this.probs = probs;
		this.cumProbs = new double[nx];
		this.cumProbs[0] = probs[0];
		for(int i=1; i<nx; i++) {
			this.cumProbs[i] = this.cumProbs[i-1] + probs[i];
		}
	}
	public int[] getValues()
	{
		return values;
	}
	public double[] getProbs()
	{
		return probs;
	}
	public double PDF(int x)
	{
		if( x >= minN && x <= minN + nx - 1) {
			return probs[x-minN];
		} else {
			return 0;
		}
	}
	public double CDF(int x)
	{
		if( x < minN) {
			return 0;
		} else if( x > minN + nx - 1) {
			return 1;
		} else {
			return cumProbs[x-minN];
		}
	}
	public void printPMF()
	{
		System.out.format("%5s%15s\n", "X=", "Probability");
		for(int i=0; i < nx; i++)
		{
			System.out.format("%5d%15.4f\n", values[i], probs[i]);
		}
	}
}