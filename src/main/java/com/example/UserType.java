package com.example;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class UserType {
    public Integer id;
    public Map<Integer, Float> matchings; // key=ad id, value=matching

    public Set<Ad> ads;// after running the algorithm, the ads the user type will see

    public UserType(Integer id) {
        this.id = id;

        this.matchings = new HashMap<>();

        this.ads = new HashSet<Ad>();
    }

    @Override
    public String toString() {
        return "user type id=" + String.valueOf(this.id) + " matchings=" + this.matchings + " " + this.ads.toString();
    }

    public void addAd(Ad ad) {
        this.ads.add(ad);
    }

    public void clearAds() {
        this.ads.clear();
    }

    public void setMatchings(Map<Integer, Float> matchings) {
        this.matchings = matchings;
    }

    public Ad removeWorstAd() {
        float minimumPrice = 1;
        Ad minimumAd = null;
        for (Ad ad : this.ads) {
            float price = ad.price * this.matchings.get(ad.id);
            if (price < minimumPrice) {
                minimumPrice = price;
                minimumAd = ad;
            }
        }
        this.ads.remove(minimumAd);
        return minimumAd;
    }

}
