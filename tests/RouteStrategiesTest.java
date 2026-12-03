import java.util.*;
public class RouteStrategiesTest {
 public static void main(String[] args){
 double[][] d={{0,2,5,3},{2,0,3,5},{5,3,0,2},{3,5,2,0}};
 for(int[] p:new int[][]{RouteStrategies.baseline(4),RouteStrategies.nearest(d),RouteStrategies.twoOpt(d)}){
 if(p.length!=4||p[0]!=0||Arrays.stream(p).distinct().count()!=4)throw new AssertionError("Invalid tour");
 }
 if(RouteStrategies.cost(d,RouteStrategies.twoOpt(d))>RouteStrategies.cost(d,RouteStrategies.nearest(d))+1e-8)throw new AssertionError("2-opt worsened tour");
 System.out.println("Route strategy checks passed");
 }
}
