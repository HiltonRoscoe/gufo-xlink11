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
 * Citation records. This is the only gate that loads the citation vocabulary.
 * Differing editions are not imported. XML Base is one of those editions.
 */
class CitationGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/xlink11#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final String CITATION = "https://hiltonroscoe.com/ns/gufo/citation#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();

    @Test
    void citationsPassTheGate() throws Exception {
        Path citations = ROOT.resolve("ontology/citations.ttl");
        String text = Files.readString(citations, StandardCharsets.UTF_8);
        assertTrue(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/citation#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlbase#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/uri#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/iri#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xml#>"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlns#>"));
        assertTrue(text.contains("XML Base (Second Edition), 28 January 2009"));
        assertTrue(text.contains("http://www.w3.org/TR/xmlbase/"));
        assertTrue(text.contains("XML Linking Language (XLink) Version 1.1, 6 May 2010"));

        Path markup = sibling("gufo-markup", "ontology/foundational.ttl");
        Path citation = sibling("gufo-citation", "ontology/gufo-citation.ttl");
        assertTrue(Files.isRegularFile(markup), "sibling repository gufo-markup will not clone or is not checked out: " + markup);
        assertTrue(Files.isRegularFile(citation), "sibling repository gufo-citation will not clone or is not checked out: " + citation);

        Path spine = ROOT.resolve("ontology/foundational.ttl");
        var cqs = CqCatalog.read(ROOT.resolve("cq/citations-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        var gate = new Gate(NS, List.of(citations), List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(CITATION, citation),
                new SupportOntology(NS, spine)),
                List.of(Bundled.gufoShapes()), cqs, null);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static Path sibling(String repo, String relative) {
        return ROOT.resolve("..").resolve(repo).resolve(relative).normalize();
    }
}
