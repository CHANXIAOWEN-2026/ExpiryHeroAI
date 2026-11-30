package expiryheroai;

import java.time.LocalDate;
import java.util.Objects;
import java.math.BigDecimal;
import waste.*;

/** Read-only statistics for the waste coach. No AI or file writes. */
public final class WasteAnalysis {
    public final long used, wasted;
    public final BigDecimal loss;
    public final int records;
    public final WasteTotals<Long> wastedByFood, wastedByReason;
    public final WasteTotals<BigDecimal> lossByFood;
    private WasteAnalysis(long u,long w,BigDecimal l,int n,WasteTotals<Long> f,WasteTotals<Long> r,WasteTotals<BigDecimal> c) {
        used=u; wasted=w; loss=l; records=n;
        wastedByFood=f.freeze(); wastedByReason=r.freeze(); lossByFood=c.freeze();
    }
    public double rate(){return used+wasted==0?0:100.0*wasted/(used+wasted);}
    /** Inclusive dates; null start means all history up to end. */
    public static WasteAnalysis analyse(WasteTracker tracker, LocalDate start, LocalDate end){
        return analyse(tracker,start,end,null);
    }
    public static WasteAnalysis analyse(WasteTracker tracker, LocalDate start, LocalDate end, String languageCode){
        Objects.requireNonNull(tracker); Objects.requireNonNull(end);
        if(start!=null && start.isAfter(end)) throw new IllegalArgumentException("Invalid period");
        long u=0,w=0; int n=0; BigDecimal l=BigDecimal.ZERO;
        WasteTotals<Long> f=new WasteTotals<>(true), r=new WasteTotals<>(false);
        WasteTotals<BigDecimal> c=new WasteTotals<>(true);
        for(int i=0;i<tracker.getCount();i++){
            UsageRecord x=tracker.getRecord(i); LocalDate d=LocalDate.parse(x.getDate());
            if(d.isAfter(end)||(start!=null&&d.isBefore(start)))continue;
            if(languageCode!=null&&!RecipeFeature.matchesLanguage(x.getFoodName(),languageCode))continue;
            int q=x.getQuantity(); if(q<=0)throw new IllegalArgumentException("Invalid quantity");
            if(x instanceof WastedRecord){WastedRecord z=(WastedRecord)x;
                if(!Double.isFinite(z.getPrice())||z.getPrice()<0)throw new IllegalArgumentException("Invalid price");
                BigDecimal cost=BigDecimal.valueOf(z.getPrice()).multiply(BigDecimal.valueOf(q));
                w+=q;l=l.add(cost);f.merge(x.getFoodName(),(long)q,Long::sum);r.merge(z.getReason(),(long)q,Long::sum);c.merge(x.getFoodName(),cost,BigDecimal::add);
            }else if("USED".equals(x.getType()))u+=q;else throw new IllegalArgumentException("Unknown record type");
            n++;
        }
        return new WasteAnalysis(u,w,l,n,f,r,c);
    }
    public static WasteAnalysis recent(WasteTracker t,int days,LocalDate today){if(days<=0)throw new IllegalArgumentException("Invalid days");return analyse(t,today.minusDays(days-1L),today);}
    public static WasteAnalysis previous(WasteTracker t,int days,LocalDate today){if(days<=0)throw new IllegalArgumentException("Invalid days");return analyse(t,today.minusDays(2L*days-1),today.minusDays(days));}
}
