package com.example;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GreedyAlgorithm {
    public void run(Seed seed, boolean random) {
        for (UserType userType : seed.userTypes.values()) {

            Map<Integer, Ad> ads = new HashMap<>(seed.ads);

            for (int i = 0; i < seed.amountOfSlots; i++) {
                Ad adMaxFitness = null;
                if (!random) {
                    adMaxFitness = this.getAdMaxFitness(userType, ads);
                } else {
                    adMaxFitness = this.getAdMaxFitnessRandom(userType, ads);
                }

                if (adMaxFitness == null) {
                    continue;
                }

                ads.remove(adMaxFitness.id);
                userType.addAd(adMaxFitness);

                // remove all the competitor ads
                for (Map.Entry<Integer, Ad> entry : (new HashMap<>(ads)).entrySet()) {
                    Ad ad = entry.getValue();
                    if (ad.company.isCompetitor(adMaxFitness.company)) {
                        ads.remove(ad.id);
                    }
                }

            }

        }
    }

    public Ad getAdMaxFitness(UserType userType, Map<Integer, Ad> ads) {
        Iterator<Ad> iterator = ads.values().iterator();
        if (!iterator.hasNext()) {
            return null;
        }

        float maxValue = -1;
        Ad adMaxFitness = iterator.next();

        for (Ad ad : ads.values()) {
            float fitness = ad.price * userType.matchings.getOrDefault(ad.id, 0.0f);
            if (fitness > maxValue) {
                maxValue = fitness;
                adMaxFitness = ad;
            }
        }

        return adMaxFitness;
    }

    public Ad getAdMaxFitnessRandom(UserType userType, Map<Integer, Ad> ads) {
        Iterator<Ad> iterator = ads.values().iterator();
        if (!iterator.hasNext()) {
            return null;
        }

        List<Ad> adsSorted = new ArrayList<Ad>(ads.values());

        adsSorted.sort(Comparator.comparingDouble(ad -> ad.price * userType.matchings.get(ad.id)));
        Collections.reverse(adsSorted);

        List<Ad> firstThree = adsSorted.subList(0, Math.min(3, adsSorted.size()));

        return firstThree.get((new Random()).nextInt(firstThree.size()));

    }

}
