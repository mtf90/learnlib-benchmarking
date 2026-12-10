package de.learnlib.benchmarking.util.service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;

import de.learnlib.benchmarking.dto.EQOConfig;
import de.learnlib.benchmarking.entity.DBExperiment;
import de.learnlib.benchmarking.entity.DBRunnerExperiment;
import de.learnlib.benchmarking.util.runner.RunnerJob;
import de.learnlib.cli.factory.EQOFactory;
import de.learnlib.cli.factory.LearnerFactory;
import de.learnlib.cli.option.Options;
import de.learnlib.cli.util.Constructor;
import de.learnlib.oracle.EquivalenceOracle;
import de.learnlib.oracle.MembershipOracle;
import io.avaje.jsonb.JsonType;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManagerFactory;
import net.automatalib.alphabet.ProceduralInputAlphabet;
import net.automatalib.automaton.procedural.SPA;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.SPASerializationProvider;
import net.automatalib.serialization.json.model.SPASpecification;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.util.automaton.procedural.SPAs;

@Singleton
public class ModelServiceSPA
        extends AbstractModelService<SPA<?, String>, Boolean, ProceduralInputAlphabet<String>, ProceduralInputs, SPASpecification> {

    private final JsonType<ProceduralInputs> alphabetParser;
    private final JsonType<SPASpecification> hypothesisParser;

    public ModelServiceSPA(JsonType<EQOConfig> eqoSerializer,
                           JsonType<ProceduralInputs> alphabetParser,
                           JsonType<SPASpecification> hypothesisParser) {
        super(Path.of("spa"), eqoSerializer);
        this.alphabetParser = alphabetParser;
        this.hypothesisParser = hypothesisParser;
    }

    @Override
    public SPASpecification hypToSpec(SPA<?, String> hyp, ProceduralInputAlphabet<String> alphabet) {
        return SPASpecification.fromSPA(hyp, alphabet);
    }

    @Override
    public String hypToJson(SPA<?, String> hyp, ProceduralInputAlphabet<String> alphabet) {
        return hypothesisParser.toJson(hypToSpec(hyp, alphabet));
    }

    @Override
    public SPASpecification jsonToSpec(String json) {
        return hypothesisParser.fromJson(json);
    }

    @Override
    public EquivalenceOracle<SPA<?, String>, String, Boolean> getEQO(EQOConfig eqoConfig,
                                                                     MembershipOracle<String, Boolean> mqo) {
        final var options = new Options();

        options.sul = Collections.emptyList();
        options.eqos = eqoConfig.oracles();
        options.eqoParams = eqoConfig.params();

        return EQOFactory.getSPAOracles(options, mqo, new DummySerializer<>());
    }

    @Override
    public Runnable createExperimentRunner(EntityManagerFactory emf,
                                           DBRunnerExperiment experiment,
                                           EQOConfig eqoConfig,
                                           Options options) {
        return new RunnerJob<>(experiment,
                               readFromPath(experiment),
                               getAlphabet(experiment),
                               emf,
                               mqo -> getEQO(eqoConfig, mqo),
                               LearnerFactory.getSPALearner(options),
                               this::hypToJson);
    }

    @Override
    public Constructor<ProceduralInputAlphabet<String>, SPA<?, String>, String, Boolean, MembershipOracle<String, Boolean>> getLearnerConstructor(
            Options options) {
        return LearnerFactory.getSPALearner(options);
    }

    @Override
    protected ProceduralInputAlphabet<String> getAlphabet(DBExperiment experiment) {
        return alphabetParser.fromJson(experiment.getAlphabetAsJson()).toAlphabet();
    }

    @Override
    public ProceduralInputs getInputs(String model) throws IOException, FormatException {
        return new ProceduralInputs((ProceduralInputAlphabet<String>) readSPA(model).alphabet);
    }

    @Override
    protected boolean testEquivalence(SPA<?, String> sul, SPA<?, String> hyp, ProceduralInputAlphabet<String> inputs) {
        return SPAs.testEquivalence(sul, hyp, inputs);
    }

    @Override
    public InputModelData<String, ? extends SPA<?, String>> readFromPath(String path)
            throws IOException, FormatException {
        return readSPA(path);
    }

    public static InputModelData<String, ? extends SPA<?, String>> readSPA(String path)
            throws IOException, FormatException {
        return SPASerializationProvider.getInstance().readModel(ROOT.resolve(path).toFile());
    }
}
