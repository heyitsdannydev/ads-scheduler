package com.example;

import org.uma.jmetal.solution.integersolution.IntegerSolution;

import java.io.IOException;
import java.util.List;

import org.uma.jmetal.algorithm.Algorithm;
import org.uma.jmetal.algorithm.singleobjective.geneticalgorithm.GeneticAlgorithmBuilder;
import org.uma.jmetal.operator.mutation.MutationOperator;
import org.uma.jmetal.operator.crossover.CrossoverOperator;
import org.uma.jmetal.operator.selection.impl.BinaryTournamentSelection;
import org.uma.jmetal.operator.selection.SelectionOperator;

import org.uma.jmetal.problem.Problem;

public class AdsProblemRunner {
    public static void main(String[] args) throws IOException {
        // eliminar los peores individuos

        Seed seed = Seed.getInstance();

        seed.saveInstance();

        seed.generate();

        Problem<IntegerSolution> problem = new AdsProblem(seed.amountOfSlots,
                seed.ads,
                seed.userTypes);

        double mutationProbability = 0.8;
        double crossoverProbability = 0.5;

        SelectionOperator selection = new BinaryTournamentSelection();

        CrossoverOperator<IntegerSolution> adsCrossover = new AdsProblemCrossoverOperator(crossoverProbability, 0.5,
                problem);

        MutationOperator<IntegerSolution> mutation = new AdsProblemMutationOperator(mutationProbability);

        GeneticAlgorithmBuilder builder = new GeneticAlgorithmBuilder<>(problem,
                adsCrossover, mutation)
                .setPopulationSize(100).setMaxEvaluations(10000).setSelectionOperator(selection);

        Algorithm<IntegerSolution> algorithm = builder.build();

        algorithm.run();

        for (int userTypeId = 1; userTypeId <= seed.userTypes.size(); userTypeId++) {
            Integer i = (int) (userTypeId - 1) * seed.amountOfSlots;
            List<Integer> adsUserType = algorithm.result().variables().subList(i, i +
                    seed.amountOfSlots);
            UserType userType = seed.userTypes.get(userTypeId);
            for (Integer adId : adsUserType) {
                Ad ad = seed.ads.get(adId);
                userType.addAd(ad);
            }
        }

        float revenueEA = seed.getRevenue();
        boolean validEA = seed.validSolution();

        seed.cleanUserTypes();

        (new GreedyAlgorithm()).run(seed, false);
        float revenueGreedy = seed.getRevenue();
        boolean validGreedy = seed.validSolution();
        seed.cleanUserTypes();

        (new RandomAlgorithm()).run(seed);
        float revenueRandom = seed.getRevenue();
        boolean validRandom = seed.validSolution();
        seed.cleanUserTypes();

        System.out.println("Revenue EA:" + revenueEA + " and is valid: " + validEA);
        System.out.println("Revenue Greedy:" + revenueGreedy + " and is valid: " + validGreedy);
        System.out.println("Revenue Random:" + revenueRandom + " and is valid: " + validRandom);

    }
}
