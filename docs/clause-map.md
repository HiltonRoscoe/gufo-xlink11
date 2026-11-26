# XLink 1.1 clause map

Pin: XML Linking Language (XLink) Version 1.1, W3C Recommendation 6 May 2010, `https://www.w3.org/TR/2010/REC-xlink11-20100506/`. Namespace `https://hiltonroscoe.com/ns/gufo/xlink11#`, prefix `xlink`.

Reference rows are fixed before any domain class. A latest-version IRI is not an edition match. A match needs the same document, the same edition, and the same date.

| Cited by Appendix A | Cited edition string | Modeled edition | Decision |
| --- | --- | --- | --- |
| XML 1.0 | Fifth Edition, 2008, at `http://www.w3.org/TR/REC-xml/` | XML 1.0 Fifth Edition, 26 November 2008 | Citation. `markup:alignsWith` the element. Not an import. |
| Namespaces in XML 1.0 | Third Edition, 2009, at `http://www.w3.org/TR/REC-xml-names/` | Namespaces in XML 1.0 Third Edition, 8 December 2009 | Citation. Not an import. No namespace class. |
| XML Base | Second Edition, 2009, at `http://www.w3.org/TR/xmlbase/` | XML Base (Second Edition), 28 January 2009 | Citation. `markup:alignsWith`. Not an import. |
| RFC 3986 | RFC 3986, 2005, `http://www.ietf.org/rfc/rfc3986.txt` | same document as `https://hiltonroscoe.com/ns/gufo/uri#` | The locator value is a legacy extended IRI, so the URI ontology is not imported and no URI class is declared. |
| RFC 3987 | RFC 3987, 2005 | the IRI ontology of January 2005 | The locator is a legacy extended IRI, not an IRI. Not an import. No IRI class. |
| Legacy extended IRIs | undated W3C Note, `http://www.w3.org/TR/leiri/` | none | Citation. No LEIRI class. |
| Charmod Fundamentals | 2005, at `http://www.w3.org/TR/charmod/` | 15 February 2005 | Citation. Not an import. |
| XML Information Set | 2004, at `http://www.w3.org/TR/xml-infoset/` | XML Information Set (Second Edition), 4 February 2004 | Citation. Not an import. No information item. |
| HyTime | ISO/IEC 10744-1992, annex 1996 | ISO/IEC 10744:1997 | Citation. `markup:alignsWith`. Not an import. |
| XLink 1.0 | 27 June 2001 | this ontology models XLink 1.1, 6 May 2010 | Citation. Not a second language. |

The base-URI quality stays `https://hiltonroscoe.com/ns/gufo/xmlbase#BaseUri`. This ontology does not declare it, does not subclass it, and does not subclass `https://hiltonroscoe.com/ns/gufo/uri#URI`. `xmlbase:hasBaseUriValue` stays a subproperty of `gufo:hasReifiedQualityValue` in the XML Base ontology. Only `ontology/base-uri-abox.ttl` in that repository imports the URI ontology.

Alignment, not subclass:

- `xlink:LinkingElement` aligns with `https://hiltonroscoe.com/ns/gufo/xml#Element` and with `https://hiltonroscoe.com/ns/gufo/xmlbase#XmlElement`.
- `xlink:HrefResolution` aligns with `https://hiltonroscoe.com/ns/gufo/xmlbase#BaseUriCalculation`. It does not align with the base-URI quality.
- `xlink:Link` aligns with `https://hiltonroscoe.com/ns/gufo/hytime#HyperlinkAnchorRelator`.
- `xlink:Traversal` aligns with `https://hiltonroscoe.com/ns/gufo/hytime#LinkTraversal`.

## Classes

A link is a relator. The element that spells it is not the relator. Traversal is an event.

| Class | Particular | Stereotype | Clause |
| --- | --- | --- | --- |
| `xlink:XLinkLanguage` | abstract individual | AbstractIndividualType | 1.1 |
| `xlink:Link` | relator | Kind | 2.1 |
| `xlink:ParticipatingResource` | object, on the kinds below | Category | 2.1 |
| `xlink:SimpleLink` | relator | SubKind of Link | 5.2 |
| `xlink:ExtendedLink` | relator | SubKind of Link | 5.1 |
| `xlink:XLinkElement` | functional complex | Kind | 4.2 |
| `xlink:LinkingElement` | functional complex | SubKind | 4.2 |
| `xlink:RemoteResource` | object | Kind. Direct parent `gufo:Object`, because no finer gUFO class applies | 2.3 |
| `xlink:Traversal` | event | EventType | 2.2 |
| `xlink:TraversalRule` | abstract individual | AbstractIndividualType | 2.2 |
| `xlink:XLinkAttribute` | intrinsic mode | Kind | 4.1 |
| `xlink:HrefAttribute` | intrinsic mode | SubKind | 5.4 |
| `xlink:HrefResolution` | abstract individual | AbstractIndividualType, subclass of `markup:Constraint` | 5.4 |

`xlink:HrefResolution` is the rule that the absolute form of a relative locator is computed by the XML Base method. It is not a quality and not a URI. The element types, the attribute subkinds, and the closed keyword individuals are in `ontology/link.ttl`.

Section 5.1 is a parent in the extractor manifest. Its classes are `xlink:ExtendedLink` and `xlink:ExtendedLinkingElement`. Coverage entries are leaves only. The `#REQUIRED` tokens in the sample DTD are DTD cardinality. The recorded rationales for those leaves say so.
