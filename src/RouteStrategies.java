import java.util.*;
public class RouteStrategies {
    public static int[] baseline(int n) {
        int[] p=new int[n]; for(int i=0;i<n;i++) p[i]=i; return p;
    }
    public static double cost(double[][] d,int[] p) {
        double s=0; for(int i=0;i<p.length;i++) s+=d[p[i]][p[(i+1)%p.length]]; return s;
    }
    public static int[] nearest(double[][] d) {
        int n=d.length; int[] p=new int[n]; boolean[] used=new boolean[n];
        if(n==0)return p; used[0]=true;
        for(int i=1;i<n;i++){int best=-1; for(int j=0;j<n;j++)
            if(!used[j]&&(best<0||d[p[i-1]][j]<d[p[i-1]][best]))best=j;
            p[i]=best;used[best]=true;}
        return p;
    }
    public static int[] twoOpt(double[][] d) {
        int[] p=nearest(d); int n=p.length;
        for(int pass=0;pass<100;pass++){boolean changed=false;
            for(int i=1;i<n-1;i++)for(int j=i+1;j<n;j++){
                int a=p[i-1],b=p[i],c=p[j],e=p[(j+1)%n];
                if(d[a][c]+d[b][e]+1e-8<d[a][b]+d[c][e]){
                    for(int l=i,r=j;l<r;l++,r--){int t=p[l];p[l]=p[r];p[r]=t;}changed=true;
                }
            } if(!changed)break;
        }return p;
    }
}
