package tech.kayys.numou.inventory.spi.integration.product;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProductIdentityMergeApplicationPortTest {

    @Test
    void appliedResultReportsUpdatedLinkCount() {
        var result = ProductIdentityMergeApplicationPort.ProductIdentityMergeApplicationResult.applied(3);

        assertEquals(ProductIdentityMergeApplicationPort.Outcome.APPLIED, result.outcome());
        assertEquals(3, result.updatedLinks());
    }

    @Test
    void duplicateAndStaleResultsCannotReportMutations() {
        var duplicate = ProductIdentityMergeApplicationPort.ProductIdentityMergeApplicationResult
                .duplicateEvent();
        var stale = ProductIdentityMergeApplicationPort.ProductIdentityMergeApplicationResult
                .staleSourceVersion();

        assertEquals(0, duplicate.updatedLinks());
        assertEquals(0, stale.updatedLinks());
        assertThrows(IllegalArgumentException.class, () ->
                new ProductIdentityMergeApplicationPort.ProductIdentityMergeApplicationResult(
                        ProductIdentityMergeApplicationPort.Outcome.DUPLICATE_EVENT, 1));
    }

    @Test
    void rejectsNegativeUpdatedLinkCount() {
        assertThrows(IllegalArgumentException.class, () ->
                ProductIdentityMergeApplicationPort.ProductIdentityMergeApplicationResult.applied(-1));
    }
}
