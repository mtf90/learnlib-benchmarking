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
import net.automatalib.automaton.procedural.SPMM;
import net.automatalib.exception.FormatException;
import net.automatalib.serialization.InputModelData;
import net.automatalib.serialization.json.SPMMSerializationProvider;
import net.automatalib.serialization.json.model.SPMMSpecification;
import net.automatalib.serialization.json.model.input.ProceduralInputs;
import net.automatalib.util.automaton.procedural.SPMMs;
import net.automatalib.word.Word;

@Singleton
public class ModelServiceSPMM
        extends AbstractModelService<SPMM<?, String, ?, String>, Word<String>, ProceduralInputAlphabet<String>, ProceduralInputs, SPMMSpecification> {

    private final JsonType<ProceduralInputs> alphabetParser;
    private final JsonType<SPMMSpecification> hypothesisParser;

    public ModelServiceSPMM(JsonType<EQOConfig> eqoSerializer,
                            JsonType<ProceduralInputs> alphabetParser,
                            JsonType<SPMMSpecification> hypothesisParser) {
        super(Path.of("spmm"), eqoSerializer);
        this.alphabetParser = alphabetParser;
        this.hypothesisParser = hypothesisParser;
    }

    @Override
    public SPMMSpecification hypToSpec(SPMM<?, String, ?, String> hyp, ProceduralInputAlphabet<String> alphabet) {
        return SPMMSpecification.fromSPMM(hyp, alphabet);
    }

    @Override
    public String hypToJson(SPMM<?, String, ?, String> hyp, ProceduralInputAlphabet<String> alphabet) {
        return hypothesisParser.toJson(hypToSpec(hyp, alphabet));
    }

    @Override
    public SPMMSpecification jsonToSpec(String json) {
        return hypothesisParser.fromJson(json);
    }

    @Override
    public EquivalenceOracle<SPMM<?, String, ?, String>, String, Word<String>> getEQO(EQOConfig eqoConfig,
                                                                                      MembershipOracle<String, Word<String>> mqo) {
        final var options = new Options();

        options.sul = Collections.emptyList();
        options.eqos = eqoConfig.oracles();
        options.eqoParams = eqoConfig.params();

        return EQOFactory.getSPMMOracles(options, mqo, new DummySerializer<>());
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
                               LearnerFactory.getSPMMLearner(options),
                               this::hypToJson);
    }

    @Override
    public Constructor<ProceduralInputAlphabet<String>, SPMM<?, String, ?, String>, String, Word<String>, MembershipOracle<String, Word<String>>> getLearnerConstructor(
            Options options) {
        return LearnerFactory.getSPMMLearner(options);
    }

    @Override
    protected ProceduralInputAlphabet<String> getAlphabet(DBExperiment experiment) {
        return alphabetParser.fromJson(experiment.getAlphabetAsJson()).toAlphabet();
    }

    @Override
    public ProceduralInputs getInputs(String model) throws IOException, FormatException {
        return new ProceduralInputs((ProceduralInputAlphabet<String>) readSPMM(model).alphabet);
    }

    @Override
    protected boolean testEquivalence(SPMM<?, String, ?, String> sul,
                                      SPMM<?, String, ?, String> hyp,
                                      ProceduralInputAlphabet<String> inputs) {
        return SPMMs.testEquivalence(sul, hyp, inputs);
    }

    @Override
    public InputModelData<String, ? extends SPMM<?, String, ?, String>> readFromPath(String path)
            throws IOException, FormatException {
        return readSPMM(path);
    }

    public static InputModelData<String, ? extends SPMM<?, String, ?, String>> readSPMM(String path)
            throws IOException, FormatException {
        return SPMMSerializationProvider.getInstance().readModel(ROOT.resolve(path).toFile());
    }
}
