import java.util.*;
import java.nio.file.*;
public class Benchmark {
 public static void main(String[] args)throws Exception{
 var g=DijkstraRoutes.buildGraph(Path.of(args[0]),5,null).graph();
 var nodes=DijkstraRoutes.largestComponent(g); Collections.sort(nodes);
 Random rng=new Random(42); Collections.shuffle(nodes,rng);
 int max=Math.min(40,nodes.size()); double[][] all=new double[max][max];
 for(int i=0;i<max;i++)for(int j=i+1;j<max;j++)all[i][j]=all[j][i]=DijkstraRoutes.dijkstra(g,nodes.get(i),nodes.get(j)).distance();
 System.out.println("stops,trial,algorithm,nanoseconds,distance_m");
 for(int size:new int[]{5,10,20,40}){if(size>max)continue;
 double[][] d=new double[size][size];for(int i=0;i<size;i++)System.arraycopy(all[i],0,d[i],0,size);
 for(int t=-10;t<30;t++)for(int a=0;a<3;a++){long start=System.nanoTime();
 int[] p=switch(a){case 0->RouteStrategies.baseline(size);case 1->RouteStrategies.nearest(d);default->RouteStrategies.twoOpt(d);};
 long ns=System.nanoTime()-start; if(t>=0)System.out.printf(Locale.ROOT,"%d,%d,%s,%d,%.6f%n",size,t,new String[]{"baseline","nearest","two_opt"}[a],ns,RouteStrategies.cost(d,p));}
 }
 }
}
