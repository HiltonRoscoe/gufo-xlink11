package com.hiltonroscoe.gufo.xlink11;

import com.hiltonroscoe.gufo.harness.Bundled;
import com.hiltonroscoe.gufo.harness.gate.CqCatalog;
import com.hiltonroscoe.gufo.harness.gate.CqSpec;
import com.hiltonroscoe.gufo.harness.gate.Gate;
import com.hiltonroscoe.gufo.harness.gate.SupportOntology;
import org.apache.jena.rdf.model.Model;
import org.apache.jena.rdf.model.ModelFactory;
import org.apache.jena.rdf.model.RDFNode;
import org.apache.jena.rdf.model.ResIterator;
import org.apache.jena.rdf.model.Statement;
import org.apache.jena.rdf.model.StmtIterator;
import org.apache.jena.vocabulary.OWL;
import org.apache.jena.vocabulary.RDF;
import org.apache.jena.vocabulary.RDFS;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Domain module. The spine stays free of domain classes.
 * XML Base is cited and aligned. It is not imported.
 */
class LinkGateTest {

    private static final String NS = "https://hiltonroscoe.com/ns/gufo/xlink11#";
    private static final String MARKUP = "https://hiltonroscoe.com/ns/gufo/markup#";
    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final List<String> FORBIDDEN_IMPORTS = List.of(
            "owl:imports <https://hiltonroscoe.com/ns/gufo/xmlbase#>",
            "owl:imports <https://hiltonroscoe.com/ns/gufo/uri#>",
            "owl:imports <https://hiltonroscoe.com/ns/gufo/iri#>",
            "owl:imports <https://hiltonroscoe.com/ns/gufo/xml#>",
            "owl:imports <https://hiltonroscoe.com/ns/gufo/xmlns#>");
    private static final Set<String> FORBIDDEN_LOCAL = Set.of("URI", "IRI", "LEIRI", "BaseUri");
    private static final Set<String> FORBIDDEN_SUPER = Set.of(
            "https://hiltonroscoe.com/ns/gufo/uri#URI",
            "https://hiltonroscoe.com/ns/gufo/iri#IRI",
            "https://hiltonroscoe.com/ns/gufo/xmlbase#BaseUri");

    @Test
    void linksPassTheGate() throws Exception {
        Path domain = ROOT.resolve("ontology/link.ttl");
        String text = Files.readString(domain, StandardCharsets.UTF_8);
        assertTrue(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xlink11#> ;"));
        assertFalse(text.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/citation#>"));
        assertFalse(text.contains("xlink:BaseUri"));
        assertFalse(text.contains("xlink:URI"));
        assertFalse(text.contains("xlink:IRI"));
        assertFalse(text.contains("xlink:LEIRI"));

        Path alignment = ROOT.resolve("ontology/alignment.ttl");
        String aligned = Files.readString(alignment, StandardCharsets.UTF_8);
        assertTrue(aligned.contains("markup:alignsWith"));
        assertTrue(aligned.contains("https://hiltonroscoe.com/ns/gufo/xmlbase#BaseUriCalculation"));
        assertTrue(aligned.contains("https://hiltonroscoe.com/ns/gufo/xmlbase#XmlElement"));
        assertFalse(aligned.contains("owl:imports <https://hiltonroscoe.com/ns/gufo/xmlbase#>"));
        assertFalse(aligned.contains("rdfs:subClassOf <https://hiltonroscoe.com/ns/gufo/xmlbase#"));
        assertFalse(aligned.contains("https://hiltonroscoe.com/ns/gufo/xmlbase#BaseUri>"));
        assertFalse(aligned.contains("https://hiltonroscoe.com/ns/gufo/uri#URI"));

        try (var walk = Files.list(ROOT.resolve("ontology"))) {
            for (Path file : walk.filter(path -> path.getFileName().toString().endsWith(".ttl")).toList()) {
                String body = Files.readString(file, StandardCharsets.UTF_8);
                for (String forbidden : FORBIDDEN_IMPORTS) {
                    assertFalse(body.contains(forbidden), file.getFileName() + " " + forbidden);
                }
                assertNoForbiddenClass(file);
            }
        }

        String questions = Files.readString(ROOT.resolve("cq/link-cq.ttl"), StandardCharsets.UTF_8);
        assertFalse(questions.contains("expectedCount 0"));

        Path markup = sibling("gufo-markup", "ontology/foundational.ttl");
        assertTrue(Files.isRegularFile(markup),
                "sibling repository gufo-markup will not clone or is not checked out: " + markup);

        Path spine = ROOT.resolve("ontology/foundational.ttl");
        var files = List.of(
                domain,
                spine,
                ROOT.resolve("ontology/link-abox.ttl"),
                alignment);
        var cqs = CqCatalog.read(ROOT.resolve("cq/link-cq.ttl"));
        var openWorld = cqs.stream().filter(CqSpec::openWorldNegative).map(CqSpec::id).toList();
        assertTrue(openWorld.isEmpty(), "open-world negative does not count: " + openWorld);

        var gate = new Gate(NS, files, List.of(
                new SupportOntology(Bundled.GUFO_IRI, Bundled.gufoOntology()),
                new SupportOntology(MARKUP, markup),
                new SupportOntology(NS, spine),
                new SupportOntology(NS + "link", domain)),
                List.of(Bundled.gufoShapes()), cqs, null);
        var result = gate.run();
        assertTrue(result.passed(), result.report());
    }

    private static void assertNoForbiddenClass(Path file) {
        Model model = ModelFactory.createDefaultModel();
        model.read(file.toUri().toString(), "TTL");
        ResIterator classes = model.listSubjectsWithProperty(RDF.type, OWL.Class);
        while (classes.hasNext()) {
            var resource = classes.next();
            if (!resource.isURIResource() || !resource.getURI().startsWith(NS)) {
                continue;
            }
            String local = resource.getURI().substring(NS.length());
            assertFalse(FORBIDDEN_LOCAL.contains(local), file.getFileName() + " declares " + local);
        }
        StmtIterator edges = model.listStatements();
        while (edges.hasNext()) {
            Statement statement = edges.next();
            if (!RDFS.subClassOf.equals(statement.getPredicate())
                    && !OWL.equivalentClass.equals(statement.getPredicate())) {
                continue;
            }
            RDFNode object = statement.getObject();
            if (object.isURIResource()) {
                assertFalse(FORBIDDEN_SUPER.contains(object.asResource().getURI()),
                        file.getFileName() + " " + statement);
            }
        }
    }

    private static Path sibling(String repo, String relative) {
        return ROOT.resolve("..").resolve(repo).resolve(relative).normalize();
    }
}
