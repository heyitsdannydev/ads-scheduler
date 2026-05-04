package com.example;

import org.uma.jmetal.operator.crossover.CrossoverOperator;
import org.uma.jmetal.solution.integersolution.IntegerSolution;
import org.uma.jmetal.problem.Problem;

import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class AdsProblemCrossoverOperator implements CrossoverOperator<IntegerSolution> {
    private double crossoverProbability;
    private Random random;
    private Seed seed;
    private Problem<IntegerSolution> problem; // to use problem.createSolution

    public AdsProblemCrossoverOperator(double crossoverProbability, double b,
            Problem<IntegerSolution> problem) {
        this.crossoverProbability = crossoverProbability;
        this.random = new Random();
        this.seed = Seed.getInstance();
        this.problem = problem;
    }

    @Override
    public List<IntegerSolution> execute(List<IntegerSolution> parents) {
        IntegerSolution parent1 = parents.get(0);
        IntegerSolution parent2 = parents.get(1);
        // System.out.println("AAAA");
        // System.out.println(parent1);
        // System.out.println("BBB");
        // System.out.println(parent2);
        // Realizamos el crossover solo si la probabilidad lo permite
        if (random.nextDouble() < crossoverProbability) {
            // Obtener las listas de variables de los padres
            List<Integer> parent1Variables = parent1.variables();
            List<Integer> parent2Variables = parent2.variables();

            int numberOfVariables = parent1Variables.size();

            // Listas para almacenar las soluciones de los hijos
            List<Integer> offspring1Variables = new ArrayList<>();
            List<Integer> offspring2Variables = new ArrayList<>();

            // Realizar el cruce por bloques de tamaño `amountOfSlots`
            for (int i = 0; i < numberOfVariables; i += this.seed.amountOfSlots) {
                // subList(i, i + slots);
                // List<Integer> lista1 = new ArrayList<>();

                for (int j = i; j < i + this.seed.amountOfSlots && j < numberOfVariables; j++) {
                    if (j < i + (this.seed.amountOfSlots / 2)) {
                        offspring1Variables.add(parent1Variables.get(j));
                        offspring2Variables.add(parent2Variables.get(j));
                    } else {
                        offspring1Variables.add(parent2Variables.get(j));
                        offspring2Variables.add(parent1Variables.get(j));
                    }
                }
            }

            if (!this.isValidSolution(offspring1Variables)) {
                offspring1Variables = this.generateValidSolution(offspring1Variables);
            }
            if (!this.isValidSolution(offspring2Variables)) {
                offspring2Variables = this.generateValidSolution(offspring2Variables);
            }

            // System.out.println("CCC");
            // System.out.println(offspring2Variables);
            // System.out.println("FINN");
            // for (int h = 1; h <= this.seed.ads.size(); h++) {
            // System.out.println(this.seed.ads.get(h).price);
            // }
            // System.out.println(this);
            List<IntegerSolution> offspring = new ArrayList(2);
            offspring.add((IntegerSolution) parent1.copy());
            offspring.add((IntegerSolution) parent2.copy());

            for (int i = 0; i < numberOfVariables; i++) {
                offspring.get(0).variables().set(i, offspring1Variables.get(i));
                offspring.get(1).variables().set(i, offspring2Variables.get(i));

            }

            return offspring;
        } else {
            // Si no se realiza el crossover, devolver los padres sin cambios
            List<IntegerSolution> offspring = new ArrayList<>(2);
            offspring.add((IntegerSolution) parent1.copy());
            offspring.add((IntegerSolution) parent2.copy());
            return offspring;
        }
    }

    @Override
    public int numberOfGeneratedChildren() {
        return 2; // Siempre generamos dos hijos
    }

    @Override
    public double crossoverProbability() {
        return this.crossoverProbability;
    }

    @Override
    public int numberOfRequiredParents() {
        return 2; // Necesitamos dos padres
    }

    private boolean isValidSolution(List<Integer> solution) {

        for (int i = 0; i < solution.size(); i += this.seed.amountOfSlots) {
            Set<Company> companySets = new HashSet<>(this.seed.ads.get((solution.get(i))).company.competitors);
            companySets.add(this.seed.ads.get((solution.get(i))).company);
            for (int j = i + 1; j < i + this.seed.amountOfSlots; j++) {
                if (companySets.contains(this.seed.ads.get((solution.get(j))).company)) {
                    return false;
                } else {
                    companySets.add(this.seed.ads.get((solution.get(j))).company);
                    companySets.addAll(this.seed.ads.get((solution.get(j))).company.competitors);
                }

            }
        }

        return true;
    }

    // Método para generar una solución válida en caso de que el cruce resulte en
    // una solución inválida
    private List<Integer> generateValidSolution(List<Integer> solution) {
        for (int i = 0; i < solution.size(); i += this.seed.amountOfSlots) {
            Set<Company> companySets = new HashSet<>(this.seed.ads.get((solution.get(i))).company.competitors);
            for (int j = i + 1; j < i + this.seed.amountOfSlots && j < solution.size(); j++) {
                if (j < i + (this.seed.amountOfSlots / 2)) {
                    companySets.addAll(this.seed.ads.get((solution.get(j))).company.competitors);
                } else {
                    // float ganancia = 0;
                    Ad maxAd = this.seed.ads.get(solution.get(i));
                    for (int k = 1; k <= this.seed.ads.size(); k++) {
                        Ad currentAd = this.seed.ads.get(k);
                        if (!companySets.contains(currentAd.company) && currentAd.price > maxAd.price) {
                            maxAd = currentAd;
                        }

                    }
                    solution.set(j, maxAd.id);
                }
            }
        }

        return solution;
    }
}