package org.xmlet.xsdparser;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.xmlet.xsdparser.core.XsdParser;
import org.xmlet.xsdparser.xsdelements.XsdAnnotatedElements;
import org.xmlet.xsdparser.xsdelements.XsdAnnotation;
import org.xmlet.xsdparser.xsdelements.XsdComplexType;
import org.xmlet.xsdparser.xsdelements.XsdSchema;

import java.net.URL;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class AttributeAndGroupReferenceAnnotationTest {

    private XsdParser parser;
    private XsdSchema schema;

    @Before
    public void setUp() {
        URL resource = AttributeAndGroupReferenceAnnotationTest.class.getResource("/attribute_group_reference_annotations.xsd");
        Assert.assertNotNull(resource);
        parser = XsdParser.fromURL(resource, null);
        Assert.assertTrue(parser.getUnsolvedReferences().stream()
                .map(item -> item.getUnsolvedReference().getRef()).collect(Collectors.joining(", ")),
                parser.getUnsolvedReferences().isEmpty());

        schema = single(parser.getResultXsdSchemas());
    }

    @Test
    public void referencesInheritACopyOfDeclarationAnnotation() {
        XsdComplexType complexType = findComplexType("inheritingElement");

        assertInheritedAnnotation(single(schema.getChildrenGroups()), complexType.getChildAsGroup(), "Group");
        assertInheritedAnnotation(single(schema.getChildrenAttributes()), single(complexType.getXsdAttributes()), "Attribute");
        assertInheritedAnnotation(single(schema.getChildrenAttributeGroups()), single(complexType.getXsdAttributeGroup()), "AttributeGroup");
    }

    @Test
    public void referenceAnnotationTakesPrecedenceOverDeclarationAnnotation() {
        XsdComplexType complexType = findComplexType("overridingElement");

        assertAnnotation(complexType.getChildAsGroup(), "Reference documentation", "Reference appinfo");
        assertAnnotation(single(complexType.getXsdAttributes()), "Reference documentation", "Reference appinfo");
        assertAnnotation(single(complexType.getXsdAttributeGroup()), "Reference documentation", "Reference appinfo");
    }

    private XsdComplexType findComplexType(String elementName) {
        return parser.getResultXsdElements().filter(element -> elementName.equals(element.getName()))
                .findFirst().orElseThrow(() -> new AssertionError("Missing element: " + elementName))
                .getXsdComplexType();
    }

    private static <T> T single(Stream<T> stream) {
        List<T> items = stream.collect(Collectors.toList());
        Assert.assertEquals(1, items.size());
        return items.get(0);
    }

    private static void assertInheritedAnnotation(XsdAnnotatedElements declaration, XsdAnnotatedElements reference, String kind) {
        assertAnnotation(declaration, kind + " documentation", kind + " appinfo");
        assertAnnotation(reference, kind + " documentation", kind + " appinfo");
        Assert.assertNotSame(declaration.getAnnotation(), reference.getAnnotation());
    }

    private static void assertAnnotation(XsdAnnotatedElements element, String documentation, String appInfo) {
        Assert.assertNotNull(element);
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
