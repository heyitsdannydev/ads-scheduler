package com.example;

import org.uma.jmetal.solution.integersolution.IntegerSolution;
import org.uma.jmetal.problem.integerproblem.impl.AbstractIntegerProblem;

import org.uma.jmetal.solution.integersolution.impl.DefaultIntegerSolution;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class AdsProblem extends AbstractIntegerProblem {
    public Map<Integer, Ad> ads;
    public Map<Integer, UserType> userTypes;
    public Integer slots;

    public Integer amountOfVariables;
    public Integer maxVariableValue;

    public Integer numberOfObjectives = 1;
    public Integer numberOfConstraints = 1;

    public AdsProblem(Integer slots, Map<Integer, Ad> ads,
            Map<Integer, UserType> userTypes) {

        this.slots = slots;
        this.ads = ads;
        this.userTypes = userTypes;

        this.amountOfVariables = slots * this.userTypes.size();

        numberOfObjectives(this.numberOfObjectives);
        numberOfConstraints(this.numberOfConstraints);
        this.maxVariableValue = this.ads.size();
        List<Integer> lowerBounds = Collections.nCopies(this.amountOfVariables, 1);
        List<Integer> upperBounds = Collections.nCopies(this.amountOfVariables, this.maxVariableValue);

        variableBounds(lowerBounds, upperBounds);
    }

    @Override
    public IntegerSolution createSolution() {
        // se invoca para inicializar toda la población
        // se puede invocar desde crossover/mutation operator

        IntegerSolution x = new DefaultIntegerSolution(this.bounds,
                this.numberOfObjectives, this.numberOfConstraints);
        Seed seed = Seed.getInstance();
        (new GreedyAlgorithm()).run(seed, true);
        int index = 0;
        for (UserType userType : seed.userTypes.values()) {
            for (Ad ad : userType.ads) {
                x.variables().set(index, ad.id);
                index += 1;
            }
        }
        seed.cleanUserTypes();

        return x;

    }

    @Override
    public IntegerSolution evaluate(IntegerSolution solution) {
        List<Integer> variables = solution.variables();

        Float sumFitnessUserType = 0.0f;

        for (int userTypeId = 1; userTypeId <= this.userTypes.size(); userTypeId++) {
            Integer i = (int) (userTypeId - 1) * slots;
            List<Integer> adsUserType = variables.subList(i, i + slots);
            Float fitnessUserType = this.evaluteUserType(userTypeId, adsUserType);
            sumFitnessUserType += fitnessUserType;
        }

        Float fitness = sumFitnessUserType / this.userTypes.size();
        solution.objectives()[0] = -fitness; // jmetal minimizes
        return solution;
    }

    public Float evaluteUserType(Integer userTypeId, List<Integer> adsUserType) {

        boolean hasDuplicates = (new HashSet<Integer>(adsUserType)).size() < adsUserType.size();

        UserType userType = this.userTypes.get(userTypeId);

        Float sumMatching = 0.0f;
        Float sumPrice = 0.0f;

        List<Company> companies = new ArrayList<Company>();

        for (Integer adId : adsUserType) {
            Ad ad = this.ads.get(adId);
            sumPrice += ad.price;

            Float adMatching = userType.matchings.getOrDefault(adId, 0.0f);
            sumMatching += adMatching;

            companies.add(ad.company);
        }

        boolean thereAreCompetitors = this.checkCompetitors(companies);

        Float avgMatching = sumMatching / this.slots;
        Float avgPrice = sumPrice / this.slots;

        Float evaluation = avgMatching * avgPrice;

        if (hasDuplicates || thereAreCompetitors) {
            evaluation -= 0.05f;
        }

        return evaluation;
    }

    public boolean checkCompetitors(List<Company> companies) {
        for (Company company : companies) {
            for (Company competitor : company.competitors) {
                if (companies.contains(competitor)) {
                    return true;
                }
            }
        }
        return false;
    }
}