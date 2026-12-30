package cz.krovak.widgetforge;
import java.util.*;

final class Boards {
    static final String[] titles={"Můj den","Pohyb","Srdce","Dech a kyslík","Spánek a klid","Trénink","Energie","Tělesné složení","Tlak a tep","Měření","Strava a pití","Kroky za týden","Spánek za týden","Tep za týden","Nejpoužívanější aplikace","Čas u obrazovky","Telefon po hodinách","Kroky a telefon","Denní přehled","Moje kombinace","Obrazovka a aplikace"};
    static final int[][] sets={
        {0,1,2,3,6,8,7,25},
        {0,3,8,10,11,7},
        {1,12,32,33,34,13},
        {2,14,1,15},
        {6,12,13,14,2},
        {7,8,3,1,15,0},
        {8,9,26,7},
        {19,21,22,23,24,20},
        {16,1,12,32},
        {17,18,16,2,1},
        {25,26,27,28,29,30,31},
        {0,3,10,8},
        {6,12,2,13},
        {32,1,33,34},
        {40,41,42,43},
        {40,44,41,42,43,45},
        {40,41,42,43},
        {0,40,3,41,8,42},
        {0,1,2,3,6,40,41,42},
        {0,1,2,40,6,3,8,41},
        {40,41,42,43}
    };
    static final int[] widths={4,3,3,2,3,4,3,4,2,3,4,4,4,4,4,3,4,3,5,4,4};
    static final int[] heights={2,2,2,1,2,2,2,2,1,2,2,2,2,2,3,2,2,2,4,2,3};
    static String title(int type,String[] names){return type>=100?titles[type-100]:names[type];}
    static int[] metrics(int type,String custom){
        if(type==119 && !custom.isEmpty()){
            ArrayList<Integer> ids=new ArrayList<>();
            for(String part:custom.split(",")){
                try{
                    int i=Integer.parseInt(part);
                    if(((i>=0 && i<35 && i!=4 && i!=5)||(i>=40&&i<=45))&&!ids.contains(i)&&ids.size()<8)ids.add(i);
                }catch(NumberFormatException ignored){}
            }
            if(!ids.isEmpty())return ids.stream().mapToInt(Integer::intValue).toArray();
        }
        if(type==4)return sets[0];
        if(type==5)return sets[14];
        if(type<100)return new int[]{type};
        return sets[type-100];
    }
}
