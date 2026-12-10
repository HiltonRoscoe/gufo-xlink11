package com.hiltonroscoe.gufo.xlink11;

import com.hiltonroscoe.gufo.harness.eventb.CamilleProject;
import com.hiltonroscoe.gufo.harness.eventb.EventBText;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Camille text is the Event-B source. The test generates the Rodin save.
 * {@link EventBText} reads that save, rejects a union the fragment cannot
 * write, and checks the coverage-row guards and actions. Each walk is one
 * occurrence: idle and the flag false, then the after-state and the flag true.
 */
class EventBBehaviorTest {

    private static final Path ROOT = Path.of(System.getProperty("project.root", ".")).toAbsolutePath();
    private static final String VOCABULARY = "https://hiltonroscoe.com/ns/gufo/eventb-coverage#";
    private static final String CLOSURE = "https://hiltonroscoe.com/ns/gufo/xlink#linking";
    private static final String SPINE = "https://hiltonroscoe.com/ns/gufo/xlink#";
    private static final Pattern RATIONALE = Pattern.compile("ebcov:rationale \"([^\"]*)\"");
    private static final String RETRIEVED = "retrieved \u2254 retrieved \u222A {link}";
    private static final String ALL_LABELS = "from \u2254 locatorLabel \u222A resourceLabel";

    @Test
    void reasonedModulesDoNotNameTheEventBVocabulary() throws Exception {
        for (String file : List.of(
                "ontology/foundational.ttl",
                "ontology/foundational-abox.ttl",
                "ontology/linking.ttl",
                "ontology/linking-abox.ttl",
                "ontology/alignment.ttl",
                "ontology/citations.ttl",
                "ontology/clauses.ttl",
                "ontology/coverage.ttl",
                "cq/foundational-cq.ttl",
                "cq/linking-cq.ttl",
                "cq/citations-cq.ttl")) {
            String text = Files.readString(ROOT.resolve(file), StandardCharsets.UTF_8);
            assertFalse(text.contains(VOCABULARY), file);
            assertFalse(text.contains("eventb/"), file);
        }
    }

    @Test
    void registriesDoNotImportTheClosure() throws Exception {
        try (var paths = Files.list(ROOT.resolve("eventb"))) {
            for (Path file : paths.filter(path -> path.toString().endsWith(".ttl")).toList()) {
                String text = Files.readString(file, StandardCharsets.UTF_8);
                assertTrue(text.contains("owl:imports <" + VOCABULARY + ">"), file.toString());
                assertFalse(text.contains("owl:imports <" + CLOSURE + ">"), file.toString());
                assertFalse(text.contains("owl:imports <" + SPINE + ">"), file.toString());
                for (String iri : List.of(
                        "https://hiltonroscoe.com/ns/gufo/xml#",
                        "https://hiltonroscoe.com/ns/gufo/xmlns#",
                        "https://hiltonroscoe.com/ns/gufo/charmod#",
                        "https://hiltonroscoe.com/ns/gufo/xptr#",
                        "https://hiltonroscoe.com/ns/gufo/uri#")) {
                    assertFalse(text.contains("owl:imports <" + iri + ">"), file + " " + iri);
                }
                Matcher rationales = RATIONALE.matcher(text);
                assertTrue(rationales.find(), file.toString());
                rationales.reset();
                while (rationales.find()) {
                    assertTrue(rationales.group(1).startsWith("event: "), file + " " + rationales.group(1));
                }
            }
        }
    }

    @Test
    void unionFormulasAreRejectedByTheFragment() throws Exception {
        var retrieved = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parseAssignment(RETRIEVED));
        assertTrue(retrieved.getMessage().contains("not Event-B text"), retrieved.getMessage());
        var labels = assertThrows(IllegalArgumentException.class,
                () -> EventBText.parseAssignment(ALL_LABELS));
        assertTrue(labels.getMessage().contains("not Event-B text"), labels.getMessage());

        String recorded = Files.readString(ROOT.resolve("eventb/linking-coverage.ttl"), StandardCharsets.UTF_8);
        assertTrue(recorded.contains(RETRIEVED), RETRIEVED);
        assertTrue(recorded.contains(ALL_LABELS), ALL_LABELS);
        try (var paths = Files.walk(ROOT.resolve("eventb"))) {
            for (Path file : paths.filter(path -> path.toString().endsWith(".camille")).toList()) {
                assertFalse(Files.readString(file).contains("\u222A"), file.toString());
            }
        }
    }

    @Test
    void traversalFollowsOnePair() throws Exception {
        Path project = check("arc-traversal", "arc-traversal-coverage.ttl", List.of(
                "xlink:EventB-arc-set",
                "xlink:EventB-arc-actuate",
                "xlink:EventB-arc-traverse",
                "xlink:EventB-arc-glue",
                "xlink:EventB-arc-onload",
                "xlink:EventB-arc-onrequest",
                "xlink:EventB-arc-href",
                "xlink:EventB-arc-count"));
        String context = Files.readString(project.resolve("XlinkArcTraversal.buc"), StandardCharsets.UTF_8);
        assertPartition(context, "actuate",
                List.of("actuateOnLoad", "actuateOnRequest", "actuateOther", "actuateNone"),
                List.of("showNone", "typeNone"));
        Map<String, ElementSpec> concrete = components(project.resolve("ArcTraversal_flag.bum"));
        assertEquals("phase=traversed\u21D4traversedFlag=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of("phase=idle", "arc\u2208Arc"), concrete.get("traverse_arc").guards);
        assertTrue(concrete.get("traverse_onLoad").guards.contains("timing=actuateOnLoad"));
        assertTrue(concrete.get("traverse_onRequest").guards.contains("timing=actuateOnRequest"));
        assertTrue(concrete.get("traverse_onRequest").guards.contains("requested=TRUE"));
        assertTrue(concrete.get("traverse_href").guards.contains("href=TRUE"));
        assertTrue(concrete.get("traverse_count").guards.contains("enough=TRUE"));
        for (String event : List.of(
                "traverse_arc", "traverse_onLoad", "traverse_onRequest", "traverse_href", "traverse_count")) {
            assertEquals("traverse", concrete.get(event).refines);
        }
        walk(concrete, "traversed", "traversedFlag", List.of(
                "traverse_arc", "traverse_onLoad", "traverse_onRequest", "traverse_href", "traverse_count"));
    }

    @Test
    void showNewOpensAFreshContext() throws Exception {
        Path project = check("show-new", "show-new-coverage.ttl", List.of(
                "xlink:EventB-show-new-present",
                "xlink:EventB-show-new-glue",
                "xlink:EventB-show-new-present-flag"));
        String context = Files.readString(project.resolve("XlinkShowNew.buc"), StandardCharsets.UTF_8);
        assertPartition(context, "show",
                List.of("showNew", "showReplace", "showEmbed", "showOther", "showNone"),
                List.of("typeNone", "actuateNone"));
        Map<String, ElementSpec> concrete = components(project.resolve("ShowNew_flag.bum"));
        assertEquals("phase=fresh\u21D4freshContext=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of("phase=idle", "show\u2208ShowKeyword", "show=showNew"), concrete.get("present").guards);
        assertEquals("present", concrete.get("present").refines);
        assertFalse(concrete.get("present").guards.contains("show=showReplace"));
        walk(concrete, "fresh", "freshContext", List.of("present"));
    }

    @Test
    void showReplaceKeepsTheSameContext() throws Exception {
        Path project = check("show-replace", "show-replace-coverage.ttl", List.of(
                "xlink:EventB-show-replace-present",
                "xlink:EventB-show-replace-glue",
                "xlink:EventB-show-replace-present-flag"));
        String context = Files.readString(project.resolve("XlinkShowReplace.buc"), StandardCharsets.UTF_8);
        assertPartition(context, "show",
                List.of("showNew", "showReplace", "showEmbed", "showOther", "showNone"),
                List.of("fresh"));
        Map<String, ElementSpec> concrete = components(project.resolve("ShowReplace_flag.bum"));
        assertEquals("phase=same\u21D4sameContext=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of("phase=idle", "show\u2208ShowKeyword", "show=showReplace"), concrete.get("present").guards);
        assertEquals("present", concrete.get("present").refines);
        walk(concrete, "same", "sameContext", List.of("present"));
    }

    @Test
    void linkbaseExtractionIsNotPresentation() throws Exception {
        Path project = check("linkbase-extract", "linkbase-extract-coverage.ttl", List.of(
                "xlink:EventB-extract",
                "xlink:EventB-extract-glue",
                "xlink:EventB-extract-flag-event"));
        Map<String, ElementSpec> concrete = components(project.resolve("LinkbaseExtract_flag.bum"));
        assertEquals("phase=extracted\u21D4extractedFlag=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of(
                "phase=idle", "linkbase\u2208BOOL", "linkbase=TRUE",
                "suspended\u2208BOOL", "suspended=FALSE",
                "endingXml\u2208BOOL", "endingXml=TRUE"), concrete.get("extract").guards);
        assertEquals("extract", concrete.get("extract").refines);
        walk(concrete, "extracted", "extractedFlag", List.of("extract"));
    }

    @Test
    void missingTypeBecomesSimple() throws Exception {
        Path project = check("type-default", "type-default-coverage.ttl", List.of(
                "xlink:EventB-type-keyword",
                "xlink:EventB-type-interpret",
                "xlink:EventB-type-glue",
                "xlink:EventB-type-interpret-flag"));
        String context = Files.readString(project.resolve("XlinkTypeDefault.buc"), StandardCharsets.UTF_8);
        assertPartition(context, "types",
                List.of("typeSimple", "typeExtended", "typeLocator", "typeArc",
                        "typeResource", "typeTitle", "typeNone"),
                List.of("idle", "showNone"));
        assertPartition(context, "phases", List.of("idle", "simple"), List.of("typeSimple"));
        Map<String, ElementSpec> concrete = components(project.resolve("TypeDefault_flag.bum"));
        assertEquals("phase=simple\u21D4interpreted=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of(
                "phase=idle", "href\u2208BOOL", "href=TRUE",
                "typed\u2208BOOL", "typed=FALSE",
                "keyword\u2208TypeKeyword", "keyword=typeSimple"), concrete.get("interpret").guards);
        assertEquals("interpret", concrete.get("interpret").refines);
        walk(concrete, "simple", "interpreted", List.of("interpret"));
    }

    @Test
    void linkbaseListForcesShowNone() throws Exception {
        Path project = check("linkbase-show", "linkbase-show-coverage.ttl", List.of(
                "xlink:EventB-lbshow-force",
                "xlink:EventB-lbshow-glue",
                "xlink:EventB-lbshow-force-flag"));
        String context = Files.readString(project.resolve("XlinkLinkbaseShow.buc"), StandardCharsets.UTF_8);
        assertPartition(context, "show",
                List.of("showNew", "showReplace", "showEmbed", "showOther", "showNone"),
                List.of("typeNone"));
        Map<String, ElementSpec> concrete = components(project.resolve("LinkbaseShow_flag.bum"));
        assertEquals("phase=forcedNone\u21D4forcedFlag=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of(
                "phase=idle", "show\u2208ShowKeyword", "show=showNone",
                "listed\u2208BOOL", "listed=TRUE"), concrete.get("force").guards);
        assertEquals("force", concrete.get("force").refines);
        walk(concrete, "forcedNone", "forcedFlag", List.of("force"));
    }

    @Test
    void linkbaseListForcesActuateOnLoad() throws Exception {
        Path project = check("linkbase-actuate", "linkbase-actuate-coverage.ttl", List.of(
                "xlink:EventB-lbact-force",
                "xlink:EventB-lbact-glue",
                "xlink:EventB-lbact-force-flag"));
        String context = Files.readString(project.resolve("XlinkLinkbaseActuate.buc"), StandardCharsets.UTF_8);
        assertPartition(context, "actuate",
                List.of("actuateOnLoad", "actuateOnRequest", "actuateOther", "actuateNone"),
                List.of("showNone"));
        Map<String, ElementSpec> concrete = components(project.resolve("LinkbaseActuate_flag.bum"));
        assertEquals("phase=forcedOnLoad\u21D4forcedFlag=TRUE", concrete.get("glue").predicate);
        assertEquals(List.of(
                "phase=idle", "timing\u2208ActuateKeyword", "timing=actuateOnLoad",
                "listed\u2208BOOL", "listed=TRUE"), concrete.get("force").guards);
        assertEquals("force", concrete.get("force").refines);
        walk(concrete, "forcedOnLoad", "forcedFlag", List.of("force"));
    }

    private static Path check(String directory, String registryName, List<String> ids) throws Exception {
        Path project = CamilleProject.generate(ROOT.resolve("eventb").resolve(directory));
        String registry = Files.readString(ROOT.resolve("eventb").resolve(registryName), StandardCharsets.UTF_8);
        Set<String> found = EventBText.check(project, registry, "xlink:EventB-");
        for (String id : ids) {
            assertTrue(found.contains(id), id);
        }
        return project;
    }

    private static void assertPartition(String contextXml, String axiom, List<String> members, List<String> absent) {
        String predicate = axiom(contextXml, axiom);
        for (String member : members) {
            assertTrue(predicate.contains("{" + member + "}"), axiom + " " + member);
            assertTrue(contextXml.contains("org.eventb.core.identifier=\"" + member + "\""), member);
        }
        for (String extra : absent) {
            assertFalse(predicate.contains("{" + extra + "}"), axiom + " " + extra);
        }
    }

    private static String axiom(String xml, String label) {
        String mark = "org.eventb.core.label=\"" + label + "\"";
        for (String line : xml.split("\n")) {
            if (!line.contains(mark)) {
                continue;
            }
            String key = "org.eventb.core.predicate=\"";
            int start = line.indexOf(key) + key.length();
            return line.substring(start, line.indexOf('"', start));
        }
        throw new AssertionError(label);
    }

    private static void walk(Map<String, ElementSpec> concrete, String after, String flag, List<String> events) {
        State start = apply(new State("idle", false), concrete.get("INITIALISATION").actions, flag);
        Set<State> seen = new LinkedHashSet<>();
        ArrayDeque<State> pending = new ArrayDeque<>();
        pending.add(start);
        while (!pending.isEmpty()) {
            State state = pending.remove();
            if (!seen.add(state)) {
                continue;
            }
            assertTrue(state.phase.equals(after) == state.flag, state.toString());
            for (String event : events) {
                if (enabled(concrete.get(event), state)) {
                    pending.add(apply(state, concrete.get(event).actions, flag));
                }
            }
        }
        assertEquals(Set.of(new State("idle", false), new State(after, true)), seen);
    }

    private static boolean enabled(ElementSpec event, State state) {
        for (String guard : event.guards) {
            if (guard.startsWith("phase=")) {
                if (!state.phase.equals(guard.substring("phase=".length()))) {
                    return false;
                }
            } else if (guard.contains("\u2208") || guard.contains("=")) {
                continue;
            } else {
                throw new AssertionError("unparsed guard " + guard);
            }
        }
        return true;
    }

    private static State apply(State state, List<String> actions, String flag) {
        State current = state;
        for (String action : actions) {
            if (action.startsWith("phase \u2254 ")) {
                current = new State(action.substring("phase \u2254 ".length()), current.flag);
            } else if (action.equals(flag + " \u2254 FALSE")) {
                current = new State(current.phase, false);
            } else if (action.equals(flag + " \u2254 TRUE")) {
                current = new State(current.phase, true);
            } else {
                throw new AssertionError("unparsed action " + action);
            }
        }
        return current;
    }

    private static Map<String, ElementSpec> components(Path file) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        Document document = factory.newDocumentBuilder().parse(file.toFile());
        Map<String, ElementSpec> specs = new LinkedHashMap<>();
        collect(document.getDocumentElement(), specs);
        return specs;
    }

    private static void collect(Element element, Map<String, ElementSpec> specs) {
        String label = element.getAttribute("org.eventb.core.label");
        String identifier = element.getAttribute("org.eventb.core.identifier");
        String name = !label.isBlank() ? label : identifier;
        if (!name.isBlank() && element.hasAttribute("org.eventb.core.predicate")
                && element.getTagName().endsWith(".invariant")) {
            specs.put(name, new ElementSpec(element.getAttribute("org.eventb.core.predicate"), List.of(), List.of(), ""));
        } else if (!name.isBlank() && element.getTagName().endsWith(".event")) {
            specs.put(name, eventSpec(element));
        }
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element nested) {
                collect(nested, specs);
            }
        }
    }

    private static ElementSpec eventSpec(Element event) {
        List<String> guards = new ArrayList<>();
        List<String> actions = new ArrayList<>();
        String refines = "";
        NodeList children = event.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (!(child instanceof Element nested)) {
                continue;
            }
            if (nested.getTagName().endsWith(".guard")) {
                guards.add(nested.getAttribute("org.eventb.core.predicate"));
            } else if (nested.getTagName().endsWith(".action")) {
                actions.add(nested.getAttribute("org.eventb.core.assignment"));
            } else if (nested.getTagName().endsWith(".refinesEvent")) {
                refines = nested.getAttribute("org.eventb.core.target");
            }
        }
        return new ElementSpec("", guards, actions, refines);
    }

    private record State(String phase, boolean flag) {
    }

    private record ElementSpec(String predicate, List<String> guards, List<String> actions, String refines) {
    }
}
