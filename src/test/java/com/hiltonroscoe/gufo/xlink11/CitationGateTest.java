package com.hiltonroscoe.gufo.xlink11;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Citation record. Loaded on its own so a differing edition is not an import.
 */
class CitationGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/xlink#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String CITATION = "https://hiltonroscoe.com/ns/gufo/citation#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void citationsRecordTheEditionGap() throws Exception {
        Path file = ROOT.resolve("ontology/citations.ttl");
        String text = Files.readString(file, StandardCharsets.UTF_8);
        for (String iri : List.of(
                "https://hiltonroscoe.com/ns/gufo/xml#",
                "https://hiltonroscoe.com/ns/gufo/xmlns#",
                "https://hiltonroscoe.com/ns/gufo/xmlbase#",
                "https://hiltonroscoe.com/ns/gufo/uri#",
                "https://hiltonroscoe.com/ns/gufo/iri#",
                "https://hiltonroscoe.com/ns/gufo/hytime#",
                "https://hiltonroscoe.com/ns/gufo/xptr#",
                "https://hiltonroscoe.com/ns/gufo/charmod#",
                "https://hiltonroscoe.com/ns/gufo/xlink#")) {
            assertFalse(text.contains("owl:imports <" + iri + ">"), iri);
        }

        var cqs = CqCatalog.read(ROOT.resolve("cq/citations-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path markup = ROOT.resolve("..").resolve("gufo-markup").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        Path citation = ROOT.resolve("..").resolve("gufo-citation").resolve("ontology").resolve("gufo-citation.ttl")
                .normalize();
        assertTrue(Files.isRegularFile(markup), "sibling ontology is required and was not found: " + markup);
        assertTrue(Files.isRegularFile(citation), "sibling ontology is required and was not found: " + citation);

        var gate = new Gate(NS, List.of(file), List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(CITATION, citation)),
                List.of(Bundled.gufoShapes()), cqs, null);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }
}
