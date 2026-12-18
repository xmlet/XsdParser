package org.xmlet.xsdparser;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.xmlet.xsdparser.core.XsdParser;
import org.xmlet.xsdparser.xsdelements.XsdAnnotation;
import org.xmlet.xsdparser.xsdelements.XsdElement;

import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;

public class ElementReferenceAnnotationTest {

    private XsdParser parser;
    private XsdElement declaration;
    private List<XsdElement> references;

    @Before
    public void setUp() {
        URL resource = ElementReferenceAnnotationTest.class.getResource("/element_reference_annotations.xsd");
        Assert.assertNotNull(resource);
        parser = XsdParser.fromURL(resource, null);
        Assert.assertTrue(parser.getUnsolvedReferences().stream()
                .map(item -> item.getUnsolvedReference().getRef()).collect(Collectors.joining(", ")),
                parser.getUnsolvedReferences().isEmpty());

        XsdElement root = findElement("root");
        declaration = findElement("annotatedElement");
        references = root.getXsdComplexType().getChildAsSequence()
                .getChildrenElements().collect(Collectors.toList());
        Assert.assertEquals(6, references.size());
    }

    @Test
    public void referenceInheritsACopyOfDeclarationAnnotation() {
        assertAnnotation(declaration, "Declaration documentation", "Declaration appinfo");
        assertAnnotation(references.get(0), "Declaration documentation", "Declaration appinfo");
        assertAnnotation(references.get(1), "Declaration documentation", "Declaration appinfo");
        Assert.assertNotSame(declaration.getAnnotation(), references.get(0).getAnnotation());
        Assert.assertNotSame(references.get(0).getAnnotation(), references.get(1).getAnnotation());

        references.get(0).getAnnotation().getDocumentations().clear();
        assertAnnotation(declaration, "Declaration documentation", "Declaration appinfo");
        assertAnnotation(references.get(1), "Declaration documentation", "Declaration appinfo");
    }

    @Test
    public void referenceAnnotationTakesPrecedenceOverDeclarationAnnotation() {
        assertAnnotation(references.get(2), "Reference documentation", "Reference appinfo");

        XsdAnnotation empty = references.get(3).getAnnotation();
        Assert.assertNotNull(empty);
        Assert.assertSame(references.get(3), empty.getParent());
        Assert.assertTrue(empty.getDocumentations().isEmpty());
        Assert.assertTrue(empty.getAppInfoList().isEmpty());
    }

    @Test
    public void annotationOnReferenceToUnannotatedElementIsPreserved() {
        Assert.assertNull(findElement("unannotatedElement").getAnnotation());

        XsdAnnotation annotation = references.get(5).getAnnotation();
        Assert.assertNotNull(annotation);
        Assert.assertSame(references.get(5), annotation.getParent());
        Assert.assertEquals("Reference documentation", annotation.getDocumentations().get(0).getContent());
        Assert.assertTrue(annotation.getAppInfoList().isEmpty());
    }

    @Test
    public void referenceToUnannotatedElementRemainsUnannotated() {
        Assert.assertNull(references.get(4).getAnnotation());
    }

    private XsdElement findElement(String name) {
        return parser.getResultXsdElements().filter(element -> name.equals(element.getName()))
                .findFirst().orElseThrow(() -> new AssertionError("Missing element: " + name));
    }

    private static void assertAnnotation(XsdElement element, String documentation, String appInfo) {
        XsdAnnotation annotation = element.getAnnotation();
        Assert.assertNotNull(annotation);
        Assert.assertSame(element, annotation.getParent());
        Assert.assertEquals(1, annotation.getDocumentations().size());
        Assert.assertEquals(1, annotation.getAppInfoList().size());
        Assert.assertEquals(documentation, annotation.getDocumentations().get(0).getContent());
        Assert.assertEquals(appInfo, annotation.getAppInfoList().get(0).getContent());
        Assert.assertSame(annotation, annotation.getDocumentations().get(0).getParent());
        Assert.assertSame(annotation, annotation.getAppInfoList().get(0).getParent());
    }
}
