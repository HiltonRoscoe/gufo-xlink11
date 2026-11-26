package com.hiltonroscoe.gufo.xlink11;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CoverageSpec;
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
 * Phase 2. A link is a relator. The linking element is not the relator.
 * Traversal is an event. Coverage is global so each encoded leaf resolves here.
 */
class LinkingGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/xlink#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void linkingPassesTheGlobalGate() throws Exception {
        var scanned = List.of(
                ROOT.resolve("ontology/foundational.ttl"),
                ROOT.resolve("ontology/linking.ttl"),
                ROOT.resolve("ontology/linking-abox.ttl"),
                ROOT.resolve("ontology/alignment.ttl"));
        String linking = Files.readString(ROOT.resolve("ontology/linking.ttl"), StandardCharsets.UTF_8);
        assertTrue(linking.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlbase#base-uri>"),
                "XML Base is imported");
        assertTrue(linking.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/iri#>"),
                "IRI is imported");
        for (Path file : scanned) {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            for (String iri : List.of(
                    "https://hiltonroscoe.com/ns/gufo/xml#",
                    "https://hiltonroscoe.com/ns/gufo/xmlns#",
                    "https://hiltonroscoe.com/ns/gufo/uri#",
                    "https://hiltonroscoe.com/ns/gufo/hytime#",
                    "https://hiltonroscoe.com/ns/gufo/xptr#",
                    "https://hiltonroscoe.com/ns/gufo/charmod#")) {
                assertFalse(text.contains("owl:imports <" + iri + ">"), file + " " + iri);
            }
        }

        var cqs = CqCatalog.read(ROOT.resolve("cq/linking-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        Path spine = ROOT.resolve("ontology/foundational.ttl");
        Path markup = ROOT.resolve("..").resolve("gufo-markup").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        Path xmlbase = ROOT.resolve("..").resolve("gufo-xmlbase").resolve("ontology").resolve("base-uri.ttl")
                .normalize();
        Path xmlbaseSpine = ROOT.resolve("..").resolve("gufo-xmlbase").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        Path iri = ROOT.resolve("..").resolve("gufo-rfc3987-iri").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        Path uri = ROOT.resolve("..").resolve("gufo-rfc3986-uri").resolve("ontology").resolve("foundational.ttl")
                .normalize();
        assertTrue(Files.isRegularFile(markup), "sibling ontology is required and was not found: " + markup);
        assertTrue(Files.isRegularFile(xmlbase), "sibling ontology is required and was not found: " + xmlbase);
        assertTrue(Files.isRegularFile(xmlbaseSpine), "sibling ontology is required and was not found: " + xmlbaseSpine);
        assertTrue(Files.isRegularFile(iri), "sibling ontology is required and was not found: " + iri);
        assertTrue(Files.isRegularFile(uri), "sibling ontology is required and was not found: " + uri);

        // linking.ttl is loaded first so the reasoner follows its imports.
        // The spine is mapped here, so this file is not treated as the spine document.
        var files = List.of(
                ROOT.resolve("ontology/linking.ttl"),
                ROOT.resolve("ontology/linking-abox.ttl"),
                ROOT.resolve("ontology/alignment.ttl"));
        var coverage = new CoverageSpec(
                ROOT.resolve("ontology/clauses.ttl"),
                ROOT.resolve("ontology/coverage.ttl"),
                null, null, null,
                ROOT.resolve("ontology/provisions.tsv"));
        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(NS, spine),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/xmlbase#base-uri", xmlbase),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/xmlbase#", xmlbaseSpine),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/iri#", iri),
                new SupportOntology("https://hiltonroscoe.com/ns/gufo/uri#", uri)),
                List.of(Bundled.gufoShapes()), cqs, coverage);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }
}
