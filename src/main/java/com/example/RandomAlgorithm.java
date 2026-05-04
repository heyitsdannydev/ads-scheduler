package com.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class RandomAlgorithm {
    public void run(Seed seed) {
        for (UserType userType : seed.userTypes.values()) {

            Map<Integer, Ad> ads = new HashMap<>(seed.ads);

            for (int i = 0; i < seed.amountOfSlots; i++) {
                Ad randomAd = this.getRandomAd(userType, ads);
                if (randomAd == null) {
                    continue;
                }

                ads.remove(randomAd.id);
                userType.addAd(randomAd);

                // remove all the competitor ads
                for (Map.Entry<Integer, Ad> entry : (new HashMap<>(ads)).entrySet()) {
                    Ad ad = entry.getValue();
                    if (ad.company.isCompetitor(randomAd.company)) {
                        ads.remove(ad.id);
                    }
                }

            }

        }
    }

    public Ad getRandomAd(UserType userType, Map<Integer, Ad> ads) {
        if (ads.isEmpty()) {
            return null;
        }
        List<Ad> values = new ArrayList<>(ads.values());
        return values.get((new Random()).nextInt(values.size()));
    }
}
