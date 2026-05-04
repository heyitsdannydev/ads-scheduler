package com.example;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.HashMap;

import org.uma.jmetal.operator.mutation.MutationOperator;
import org.uma.jmetal.solution.integersolution.IntegerSolution;

public class AdsProblemMutationOperator implements MutationOperator<IntegerSolution> {
    private final double mutationProbability;

    public AdsProblemMutationOperator(double mutationProbability) {
        this.mutationProbability = mutationProbability;
    }

    @Override
    public IntegerSolution execute(IntegerSolution solution) {
        // trata de reemplazar las publicidades repetidas
        // por las mejores publicidades (según el algoritmo greedy) que sean válidas

        if ((new Random()).nextFloat() > this.mutationProbability) {
            return solution;
        }

        Seed seed = Seed.getInstance();
        seed.cleanUserTypes();

        // asigno las ads a partir del vector de variables
        for (int userTypeId = 1; userTypeId <= seed.userTypes.size(); userTypeId++) {
            int i = (int) (userTypeId - 1) * seed.amountOfSlots;
            List<Integer> adsUserType = solution.variables().subList(i, i + seed.amountOfSlots);
            for (int adId : adsUserType) {
                Ad ad = seed.ads.get(adId);
                UserType userType = seed.userTypes.get(userTypeId);
                userType.addAd(ad);
            }
        }

        for (UserType userType : seed.userTypes.values()) {

            Map<Integer, Ad> ads = new HashMap<>(seed.ads);

            // las ads que ya tiene asignadas
            for (Ad ad : userType.ads) {
                ads.remove(ad.id);

                // remuevo todas las ads competidoras
                for (Map.Entry<Integer, Ad> entry : (new HashMap<>(ads)).entrySet()) {
                    Ad adCompetitor = entry.getValue();
                    if (ad.company.isCompetitor(adCompetitor.company)) {
                        ads.remove(adCompetitor.id);
                    }
                }
            }

            // trato de asignar los lugares libres con la mejor publicidad
            while (userType.ads.size() < seed.amountOfSlots && !ads.isEmpty()) {
                // encuentro la mejor publicidad
                float maxPrice = 0;
                Ad maxAd = null;
                for (Ad ad : ads.values()) {
                    float price = ad.price * userType.matchings.get(ad.id);
                    if (price > maxPrice) {
                        maxPrice = price;
                        maxAd = ad;
                    }
                }
                userType.addAd(maxAd);
                ads.remove(maxAd.id);

                // remuevo todas las ads competidoras
                for (Map.Entry<Integer, Ad> entry : (new HashMap<>(ads)).entrySet()) {
                    Ad adCompetitor = entry.getValue();
                    if (maxAd.company.isCompetitor(adCompetitor.company)) {
                        ads.remove(adCompetitor.id);
                    }
                }
            }
        }

        int userTypeIndex = 1;
        int i = 0;
        for (UserType userType : seed.userTypes.values()) {
            for (Ad ad : userType.ads) {
                solution.variables().set(i, ad.id);
                i += 1;
            }
            i = seed.amountOfSlots * userTypeIndex - 1;
            userTypeIndex += 1;
        }

        seed.cleanUserTypes();

        return solution;
    }

    @Override
    public double mutationProbability() {
        return mutationProbability;
    }
}
