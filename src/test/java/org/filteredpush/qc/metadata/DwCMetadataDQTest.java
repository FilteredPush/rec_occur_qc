/**
 * DwCMetadataDQTest.java
 *
 * Copyright 2022 President and Fellows of Harvard College
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License. 
 *
 */
package org.filteredpush.qc.metadata;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.datakurator.ffdq.api.DQResponse;
import org.datakurator.ffdq.api.result.AmendmentValue;
import org.datakurator.ffdq.api.result.ComplianceValue;
import org.datakurator.ffdq.api.result.IssueValue;
import org.datakurator.ffdq.api.result.NumericalValue;
import org.datakurator.ffdq.model.ResultState;
import org.filteredpush.qc.metadata.DwCMetadataDQ;
import org.filteredpush.qc.metadata.DwCMetadataDQDefaults;
import org.filteredpush.qc.metadata.util.MetadataSingleton;
import org.junit.Test;

/**
 * @author mole
 *
 */
public class DwCMetadataDQTest {

	private static final Log logger = LogFactory.getLog(DwCMetadataDQTest.class);

	protected static final String dcTypeLiterals = "Collection,Dataset,Event,Image,InteractiveResource,MovingImage,PhysicalObject,Service,Software,Sound,StillImage,Text";

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#issueDatageneralizationsNotempty(java.lang.String)}.
	 */
	@Test
	public void issueDatageneralizationsNotempty() {

		String dataGeneralizations = "foo";
		DQResponse<IssueValue> result = DwCMetadataDQ.issueDatageneralizationsNotempty(dataGeneralizations);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(IssueValue.POTENTIAL_ISSUE.getLabel(), result.getValue().getLabel());

		dataGeneralizations = "placed on quarter degree grid";
		result = DwCMetadataDQ.issueDatageneralizationsNotempty(dataGeneralizations);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(IssueValue.POTENTIAL_ISSUE.getLabel(), result.getValue().getLabel());

		dataGeneralizations = "";
		result = DwCMetadataDQ.issueDatageneralizationsNotempty(dataGeneralizations);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(IssueValue.NOT_ISSUE.getLabel(), result.getValue().getLabel());

		dataGeneralizations = " "; // space only
		result = DwCMetadataDQ.issueDatageneralizationsNotempty(dataGeneralizations);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(IssueValue.NOT_ISSUE.getLabel(), result.getValue().getLabel());

		dataGeneralizations = null;
		DQResponse<IssueValue> response = DwCMetadataDQ.issueDatageneralizationsNotempty(dataGeneralizations);
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), response.getResultState().getLabel());
		assertEquals(IssueValue.NOT_ISSUE.getLabel(), response.getValue().getLabel());

		dataGeneralizations = "Some generalization";
		response = DwCMetadataDQ.issueDatageneralizationsNotempty(dataGeneralizations);
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), response.getResultState().getLabel());
		assertEquals(IssueValue.POTENTIAL_ISSUE.getLabel(), response.getValue().getLabel());
	}
	
	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationTypeStatusStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationTypeStatustandard() {
		String typeStatus = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationTypestatusStandard(typeStatus,"GBIF TypeStatus Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());
		
		typeStatus = "Holotype | Paratype";
		result = DwCMetadataDQDefaults.validationTypestatusStandard(typeStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());
		
		typeStatus = "Holotype of Aus bus | Paratype of Cus bus ";
		result = DwCMetadataDQDefaults.validationTypestatusStandard(typeStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());
		
		typeStatus = "Holotype | Foo";
		result = DwCMetadataDQDefaults.validationTypestatusStandard(typeStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		typeStatus = null;
    	result = DwCMetadataDQ.validationTypestatusStandard(typeStatus, "GBIF TypeStatus Vocabulary");
    	logger.debug(result.getComment());
    	assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
    	assertNotNull(result.getComment());

		typeStatus = "";
    	result = DwCMetadataDQ.validationTypestatusStandard(typeStatus, "GBIF TypeStatus Vocabulary");
    	logger.debug(result.getComment());
    	assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
    	assertNotNull(result.getComment());

		typeStatus = "Isosyntype | Isosyntype";
		result = DwCMetadataDQDefaults.validationTypestatusStandard(typeStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		typeStatus = "Cotype";
		result = DwCMetadataDQDefaults.validationTypestatusStandard(typeStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());
	} 

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentTypestatusStandardized(java.lang.String)}.
	 */
	@Test
	public void testAmendmentTypestatusStandardized() {

		String typeStatus = "";
		DQResponse<AmendmentValue> result = DwCMetadataDQ.amendmentTypestatusStandardized(typeStatus, "GBIF TypeStatus Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());
	
		typeStatus = " holotype";
		result = DwCMetadataDQ.amendmentTypestatusStandardized(typeStatus, "GBIF TypeStatus Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals("Holotype", result.getValue().getObject().get("dwc:typeStatus"));
		assertNotNull(result.getComment());
	
		typeStatus = " holotype of Aus bus";
		result = DwCMetadataDQ.amendmentTypestatusStandardized(typeStatus, "GBIF TypeStatus Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals("Holotype of Aus bus", result.getValue().getObject().get("dwc:typeStatus"));
		assertNotNull(result.getComment());
	
		typeStatus = " holotype of Aus bus | Paratype of Cus bus";
		result = DwCMetadataDQ.amendmentTypestatusStandardized(typeStatus, "GBIF TypeStatus Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals("Holotype of Aus bus | Paratype of Cus bus", result.getValue().getObject().get("dwc:typeStatus"));
		assertNotNull(result.getComment());
	
		
	}
	
	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationLicenseStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationLicenseStandard() {
		String license = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "";
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());

		license = "https://creativecommons.org/licenses/by-sa/4.0/";
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https://creativecommons.org/licenses/by-sa/4.0/deed";
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https://creativecommons.org/licenses/by-sa/4.0/legalcode.es";
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https://creativecommons.org/licenses/by-sa/4.0/deed.zh-hans";
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https://creativecommons.org/publicdomain/zero/1.0/";
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https://creativecommons.org/publicdomain/zero/1.0/deed";
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https://creativecommons.org/publicdomain/zero/1.0/deed.en";
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https://creativecommons.org/publicdomain/zero/1.0/legalcode.es";
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "CC BY-SA"; // string literal, not appropriate for license.
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "CC_BY_SA_4_0"; // GBIF internal string constant
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https://creativecommons.org/licenses/by-sa/4.0/deed.zz"; // not a language code
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https//creativecommons.org/licenses/by-sa/4.0/deed.cy"; // no translation (yet)
		result = DwCMetadataDQDefaults.validationLicenseStandard(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		license = "https://creativecommons.org/licenses/by-sa/4.0/";
		result = DwCMetadataDQ.validationLicenseStandard(license, "https://invalid/invalidauthority");
		logger.debug(result.getComment());
		assertEquals(ResultState.EXTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());
	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentDctypeStandardized(java.lang.String)}.
	 */
	@Test
	public void testAmendmentDctypeStandardized() {

		String dcType = "";
		DQResponse<AmendmentValue> result = DwCMetadataDQ.amendmentDctypeStandardized(dcType);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		ArrayList<String> dcTypeLiteralList = new ArrayList<String>(Arrays.asList(dcTypeLiterals.split(",")));
		Iterator<String> i = dcTypeLiteralList.iterator();
		while (i.hasNext()) {
			dcType = i.next();

			result = DwCMetadataDQ.amendmentDctypeStandardized(dcType);
			logger.debug(result.getComment());
			assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
			assertNull(result.getValue());
			assertNotNull(result.getComment());

			result = DwCMetadataDQ.amendmentDctypeStandardized(dcType + " ");
			logger.debug(result.getComment());
			assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
			assertEquals(dcType, result.getValue().getObject().get("dc:type"));
			assertNotNull(result.getComment());

			result = DwCMetadataDQ.amendmentDctypeStandardized("https://purl.org/dc/dcmitype/" + dcType);
			logger.debug(result.getComment());
			assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
			assertEquals(dcType, result.getValue().getObject().get("dc:type"));
			assertNotNull(result.getComment());

			result = DwCMetadataDQ.amendmentDctypeStandardized("http://purl.org/dc/dcmitype/" + dcType);
			logger.debug(result.getComment());
			assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
			assertEquals(dcType, result.getValue().getObject().get("dc:type"));
			assertNotNull(result.getComment());

			result = DwCMetadataDQ.amendmentDctypeStandardized(dcType.substring(0, dcType.length() - 1) + "l");
			logger.debug(result.getComment());
			assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
			assertEquals(dcType, result.getValue().getObject().get("dc:type"));
			assertNotNull(result.getComment());
		}

		dcType = "evnt";
		result = DwCMetadataDQ.amendmentDctypeStandardized(dcType);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals("Event", result.getValue().getObject().get("dc:type"));
		assertNotNull(result.getComment());

		dcType = "foo";
		result = DwCMetadataDQ.amendmentDctypeStandardized(dcType);
		logger.debug(result.getComment());
		assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationOccurrenceidNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationOccurrenceidNotempty() {

		// Specification
		// COMPLIANT if dwc:occurrenceID is not EMPTY; otherwise NOT_COMPLIANT
		//

		String occurrenceId = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationOccurrenceidNotempty(occurrenceId);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());

		occurrenceId = "";
		result = DwCMetadataDQ.validationOccurrenceidNotempty(occurrenceId);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationBasisofrecordNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationBasisofrecordNotempty() {

		// Specification
		// COMPLIANT if dwc:basisOfRecord is not EMPTY; otherwise NOT_COMPLIANT
		//

		String basisOfRecord = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationBasisofrecordNotempty(basisOfRecord);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());

		basisOfRecord = "";
		result = DwCMetadataDQ.validationBasisofrecordNotempty(basisOfRecord);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentBasisofrecordStandardized(java.lang.String)}.
	 */
	@Test
	public void testAmendmentBasisofrecordStandardized() {
		// EXTERNAL_PREREQUISITES_NOT_MET if the bdqval:sourceAuthority
		// is not available; INTERNAL_PREREQUISITES_NOT_MET if dwc:basisOfRecord
		// is EMPTY; AMENDED the value of dwc:basisOfRecord if it could
		// be unambiguously interpreted as a value in bdqval:sourceAuthority;
		// otherwise NOT_AMENDED bdqval:sourceAuthority default = "Darwin
		// Core basisOfRecord" {[https://dwc.tdwg.org/terms/#dwc:basisOfRecord]}
		// {dwc:basisOfRecord vocabulary
		// [https://rs.gbif.org/vocabulary/dwc/basis_of_record.xml]}
		//
		List<String> basisOfRecordLiteralListSpaces = List.of("Dataset", "Event", "Event Attribute",
				"Event Measurement", "Fossil Specimen", "Geological Context", "Human Observation", "Identification",
				"Living Specimen", "Location", "Machine Observation", "Material Citation", "Material Sample",
				"Measurement or Fact", "Occurrence", "Occurrence Measurement", "Organism", "Preserved Specimen",
				"Resource Relationship", "Sample", "Sample Attribute", "Sampling Event", "Sampling Location", "Taxon");
		List<String> values = List.of("Dataset", "Event", "EventAttribute", "EventMeasurement", "FossilSpecimen",
				"GeologicalContext", "HumanObservation", "Identification", "LivingSpecimen", "Location",
				"MachineObservation", "MaterialCitation", "MaterialSample", "MeasurementOrFact", "Occurrence",
				"OccurrenceMeasurement", "Organism", "PreservedSpecimen", "ResourceRelationship", "Sample",
				"SampleAttribute", "SamplingEvent", "SamplingLocation", "Taxon");

		String basisOfRecord = "";
		String sourceAuthority = "Darwin Core basisOfRecord";
		DQResponse<AmendmentValue> result = DwCMetadataDQ.amendmentBasisofrecordStandardized(basisOfRecord,
				sourceAuthority);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		basisOfRecord = "Fossil Specimen";
		result = DwCMetadataDQ.amendmentBasisofrecordStandardized(basisOfRecord, sourceAuthority);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertNotNull(result.getValue());
		assertEquals("FossilSpecimen", result.getValue().getObject().get("dwc:basisOfRecord"));
		assertNotNull(result.getComment());
		
		// unique substring
		basisOfRecord = "Fossil";
		result = DwCMetadataDQ.amendmentBasisofrecordStandardized(basisOfRecord, sourceAuthority);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertNotNull(result.getValue());
		assertEquals("FossilSpecimen", result.getValue().getObject().get("dwc:basisOfRecord"));
		assertNotNull(result.getComment());
		
		// non unique substring
		basisOfRecord = "Observatpom";
		result = DwCMetadataDQ.amendmentBasisofrecordStandardized(basisOfRecord, sourceAuthority);
		logger.debug(result.getComment());
		assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		Iterator<String> i = values.iterator();
		while (i.hasNext()) {
			basisOfRecord = i.next();
			result = DwCMetadataDQ.amendmentBasisofrecordStandardized(basisOfRecord, sourceAuthority);
			logger.debug(result.getComment());
			assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
			assertNull(result.getValue());
			assertNotNull(result.getComment());

			String testVal = " " + basisOfRecord + ". ";
			result = DwCMetadataDQ.amendmentBasisofrecordStandardized(testVal, sourceAuthority);
			logger.debug(result.getComment());
			assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
			assertNotNull(result.getValue());
			assertEquals(basisOfRecord, result.getValue().getObject().get("dwc:basisOfRecord"));
			assertNotNull(result.getComment());
		}

		i = basisOfRecordLiteralListSpaces.iterator();
		while (i.hasNext()) {
			basisOfRecord = i.next();
			String matchVal = basisOfRecord.replaceAll(" ", "");
			if (matchVal.equals("MeasurementorFact")) {
				matchVal = "MeasurementOrFact";
			}

			String testVal = " " + basisOfRecord + " ";
			result = DwCMetadataDQ.amendmentBasisofrecordStandardized(testVal, sourceAuthority);
			logger.debug(result.getComment());
			assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
			assertNotNull(result.getValue());
			assertEquals(matchVal, result.getValue().getObject().get("dwc:basisOfRecord"));
			assertNotNull(result.getComment());
		}

		basisOfRecord = "French"; // not a basisOfRecord
		result = DwCMetadataDQ.amendmentBasisofrecordStandardized(basisOfRecord, sourceAuthority);
		logger.debug(result.getComment());
		assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		basisOfRecord = "Datasets"; // soundex Dataset
		result = DwCMetadataDQ.amendmentBasisofrecordStandardized(basisOfRecord, sourceAuthority);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertNotNull(result.getValue());
		assertEquals("Dataset", result.getValue().getObject().get("dwc:basisOfRecord"));
		assertNotNull(result.getComment());
	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationDctypeStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationDctypeStandard() {

		String dcType = "PhysicalObject";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationDctypeStandard(dcType);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		ArrayList<String> dcTypeLiteralList = new ArrayList<String>(Arrays.asList(dcTypeLiterals.split(",")));
		Iterator<String> i = dcTypeLiteralList.iterator();
		while (i.hasNext()) {
			dcType = i.next();

			result = DwCMetadataDQ.validationDctypeStandard(dcType);
			logger.debug(result.getComment());
			assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
			assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
			assertNotNull(result.getComment());

			dcType = " " + dcType;
			result = DwCMetadataDQ.validationDctypeStandard(dcType);
			logger.debug(result.getComment());
			assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
			assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
			assertNotNull(result.getComment());

		}

		dcType = "";
		result = DwCMetadataDQ.validationDctypeStandard(dcType);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		dcType = "foo";
		result = DwCMetadataDQ.validationDctypeStandard(dcType);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		// correct value for dcterms:type, but not for dctype
		dcType = "http://purl.org/dc/dcmitype/Collection";
		result = DwCMetadataDQ.validationDctypeStandard(dcType);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#issueEstablishmentmeansNotempty(java.lang.String)}.
	 */
	@Test
	public void testIssueEstablishmentmeansNotempty() {

		// Specification
		// POTENTIAL_ISSUE if dwc:establishmentMeans is not EMPTY;
		// otherwise NOT_ISSUE

		String establishmentMeans = "foo";
		DQResponse<IssueValue> result = DwCMetadataDQ.issueEstablishmentmeansNotempty(establishmentMeans);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(IssueValue.POTENTIAL_ISSUE.getLabel(), result.getValue().getLabel());

		establishmentMeans = "";
		result = DwCMetadataDQ.issueEstablishmentmeansNotempty(establishmentMeans);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(IssueValue.NOT_ISSUE.getLabel(), result.getValue().getLabel());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationLicenseNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationLicenseNotempty() {

		// Specification
		// COMPLIANT if dcterms:license is not EMPTY; otherwise NOT_COMPLIANT
		//
		String license = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationLicenseNotempty(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());

		license = "";
		result = DwCMetadataDQ.validationLicenseNotempty(license);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationDctypeNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationDctypeNotempty() {

		// Specification
		// COMPLIANT if dc:type is not EMPTY; otherwise NOT_COMPLIANT
		//

		String dcType = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationDctypeNotempty(dcType);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());

		dcType = "";
		result = DwCMetadataDQ.validationDctypeNotempty(dcType);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationBasisofrecordStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationBasisofrecordStandard() {

		// EXTERNAL_PREREQUISITES_NOT_MET if the bdqval:sourceAuthority
		// is not available; INTERNAL_PREREQUISITES_NOT_MET if dwc:basisOfRecord
		// is EMPTY; COMPLIANT if the value of dwc:basisOfRecord is
		// valid using the bdqval:sourceAuthority; otherwise NOT_COMPLIANT

		String basisOfRecord = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQDefaults.validationBasisofrecordStandard(basisOfRecord);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());

		basisOfRecord = "";
		result = DwCMetadataDQDefaults.validationBasisofrecordStandard(basisOfRecord);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());

		basisOfRecord = "Fossil Specimen";
		result = DwCMetadataDQDefaults.validationBasisofrecordStandard(basisOfRecord);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());

		basisOfRecord = "FossilSpecimen";
		result = DwCMetadataDQDefaults.validationBasisofrecordStandard(basisOfRecord);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationOccurrencestatusStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationOccurrencestatusStandard() {

		// Specification
		// EXTERNAL_PREREQUISITES_NOT_MET if the bdqval:sourceAuthority
		// is not available; INTERNAL_PREREQUISITES_NOT_MET if dwc:occurrenceStatus
		// is EMPTY; COMPLIANT if the value of dwc:occurrenceStatus

		String occurrenceStatus = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQDefaults.validationOccurrencestatusStandard(occurrenceStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());

		occurrenceStatus = "present";
		result = DwCMetadataDQDefaults.validationOccurrencestatusStandard(occurrenceStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());

		occurrenceStatus = "absent";
		result = DwCMetadataDQDefaults.validationOccurrencestatusStandard(occurrenceStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());

		occurrenceStatus = "Present";
		result = DwCMetadataDQDefaults.validationOccurrencestatusStandard(occurrenceStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());

		occurrenceStatus = "";
		result = DwCMetadataDQDefaults.validationOccurrencestatusStandard(occurrenceStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationOccurrencestatusNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationOccurrencestatusNotempty() {

		// Specification
		// COMPLIANT if dwc:occurrenceStatus is not EMPTY; otherwise
		// NOT_COMPLIANT

		String occurrenceStatus = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationOccurrencestatusNotempty(occurrenceStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());

		occurrenceStatus = "";
		result = DwCMetadataDQ.validationOccurrencestatusNotempty(occurrenceStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationPathwayNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationPathwayNotempty() {

		String pathway = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationPathwayNotempty(pathway);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		pathway = "";
		result = DwCMetadataDQ.validationPathwayNotempty(pathway);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationDegreeofestablishmentNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationDegreeofestablishmentNotempty() {

		String degreeOfEstablishment = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ
				.validationDegreeofestablishmentNotempty(degreeOfEstablishment);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		degreeOfEstablishment = "";
		result = DwCMetadataDQ.validationDegreeofestablishmentNotempty(degreeOfEstablishment);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationReproductiveconditionNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationReproductiveconditionNotempty() {

		String reproductiveCondition = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ
				.validationReproductiveconditionNotempty(reproductiveCondition);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		reproductiveCondition = "";
		result = DwCMetadataDQ.validationReproductiveconditionNotempty(reproductiveCondition);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationRelationshipofresourceNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationRelationshipofresourceNotempty() {

		String relationshipOfResource = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ
				.validationRelationshipofresourceNotempty(relationshipOfResource);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		relationshipOfResource = "";
		result = DwCMetadataDQ.validationRelationshipofresourceNotempty(relationshipOfResource);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationLifestageNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationLifestageNotempty() {

		String lifeStage = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationLifestageNotempty(lifeStage);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		lifeStage = "";
		result = DwCMetadataDQ.validationLifestageNotempty(lifeStage);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationRecordnumberNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationRecordnumberNotempty() {

		String recordNumber = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationRecordnumberNotempty(recordNumber);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		recordNumber = "";
		result = DwCMetadataDQ.validationRecordnumberNotempty(recordNumber);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationSexNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationSexNotempty() {

		String sex = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationSexNotempty(sex);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		sex = "";
		result = DwCMetadataDQ.validationSexNotempty(sex);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationSexStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationSexStandard() {
		String sex = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationSexStandard(sex, "GBIF Sex Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		sex = "";
		result = DwCMetadataDQ.validationSexStandard(sex, "GBIF Sex Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());

		sex = "Male";
		result = DwCMetadataDQ.validationSexStandard(sex, "GBIF Sex Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		sex = "Female";
		result = DwCMetadataDQ.validationSexStandard(sex, "GBIF Sex Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		sex = "Indeterminado"; // es translation label
		result = DwCMetadataDQ.validationSexStandard(sex, "GBIF Sex Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		Map<String, List<String>> vocabulary = MetadataSingleton.getInstance().getSexTerms();
		Set<String> keys = vocabulary.keySet();
		Iterator<String> i = keys.iterator();
		while (i.hasNext()) {
			sex = i.next();
			result = DwCMetadataDQ.validationSexStandard(sex, "GBIF Sex Vocabulary");
			logger.debug(result.getComment());
			assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
			assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
			assertNotNull(result.getComment());

			if (sex.equals(sex.toLowerCase())) {
				sex = sex.toUpperCase();
				result = DwCMetadataDQ.validationSexStandard(sex, "GBIF Sex Vocabulary");
				logger.debug(result.getComment());
				assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
				assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
				assertNotNull(result.getComment());
			} else {
				sex = sex.toLowerCase();
				result = DwCMetadataDQ.validationSexStandard(sex, "GBIF Sex Vocabulary");
				logger.debug(result.getComment());
				assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
				assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
				assertNotNull(result.getComment());
			}
		}

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentSexStandardized(java.lang.String, java.lang.String)}.
	 */
	@Test
	public void testAmendmentSexStandardized() {

		String sex = "";
		DQResponse<AmendmentValue> result = DwCMetadataDQ.amendmentSexStandardized(sex, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		Map<String, String> vocabulary = MetadataSingleton.getInstance().getSexValues();
		Set<String> keys = vocabulary.keySet();
		Iterator<String> i = keys.iterator();
		while (i.hasNext()) {
			sex = i.next();
			if (MetadataSingleton.getInstance().getSexTerms().containsKey(sex)) {
				result = DwCMetadataDQ.amendmentSexStandardized(sex, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
				assertNull(result.getValue());
				assertNotNull(result.getComment());
			} else {
				String match = MetadataSingleton.getInstance().getSexValues().get(sex);
				result = DwCMetadataDQ.amendmentSexStandardized(sex, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
				assertEquals(match, result.getValue().getObject().get("dwc:sex"));
				assertNotNull(result.getComment());

				if (sex.equals(sex.toLowerCase())) {
					sex = sex.toUpperCase();
				} else {
					sex = sex.toLowerCase();
				}
				result = DwCMetadataDQ.amendmentSexStandardized(sex, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
				assertEquals(match, result.getValue().getObject().get("dwc:sex"));
				assertNotNull(result.getComment());
				
			}
		}

		sex = "m"; // could match male or mixed
		result = DwCMetadataDQ.amendmentSexStandardized(sex, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		sex = "f";
		result = DwCMetadataDQ.amendmentSexStandardized(sex, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals("Female", result.getValue().getObject().get("dwc:sex"));
		assertNotNull(result.getComment());
		
		sex = "f.";
		result = DwCMetadataDQ.amendmentSexStandardized(sex, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals("Female", result.getValue().getObject().get("dwc:sex"));
		assertNotNull(result.getComment());
		
	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationDegreeofestablishmentStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationDegreeofestablishmentStandard() {
		String degreeOfEstablishment = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationDegreeofestablishmentStandard(
				degreeOfEstablishment, "GBIF DegreeOfEstablishment Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		degreeOfEstablishment = "";
		result = DwCMetadataDQ.validationDegreeofestablishmentStandard(degreeOfEstablishment,
				"GBIF DegreeOfEstablishment Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());

		degreeOfEstablishment = "managed";
		result = DwCMetadataDQ.validationDegreeofestablishmentStandard(degreeOfEstablishment,
				"GBIF DegreeOfEstablishment Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		degreeOfEstablishment = "naturalized";
		result = DwCMetadataDQ.validationDegreeofestablishmentStandard(degreeOfEstablishment,
				"GBIF DegreeOfEstablishment Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		Map<String, List<String>> vocabulary = MetadataSingleton.getInstance().getDegreeOfEstablishmentTerms();
		Set<String> keys = vocabulary.keySet();
		Iterator<String> i = keys.iterator();
		while (i.hasNext()) {
			degreeOfEstablishment = i.next();
			result = DwCMetadataDQ.validationDegreeofestablishmentStandard(degreeOfEstablishment,
					"GBIF DegreeOfEstablishment Vocabulary");
			logger.debug(result.getComment());
			assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
			assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
			assertNotNull(result.getComment());

			if (degreeOfEstablishment.equals(degreeOfEstablishment.toLowerCase())) {
				degreeOfEstablishment = degreeOfEstablishment.toUpperCase();
				result = DwCMetadataDQ.validationDegreeofestablishmentStandard(degreeOfEstablishment,
						"GBIF DegreeOfEstablishment Vocabulary");
				logger.debug(result.getComment());
				assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
				assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
				assertNotNull(result.getComment());
			} else {
				degreeOfEstablishment = degreeOfEstablishment.toLowerCase();
				result = DwCMetadataDQ.validationDegreeofestablishmentStandard(degreeOfEstablishment,
						"GBIF DegreeOfEstablishment Vocabulary");
				logger.debug(result.getComment());
				assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
				assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
				assertNotNull(result.getComment());
			}
		}

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentDegreeOfEstablishmentStandardized(java.lang.String, java.lang.String)}.
	 */
	@Test
	public void testAmendmentDegreeOfEstablishmentStandardized() {

		String degreeOfEstablishment = "";
		DQResponse<AmendmentValue> result = DwCMetadataDQ
				.amendmentDegreeofestablishmentStandardized(degreeOfEstablishment, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		Map<String, String> vocabulary = MetadataSingleton.getInstance().getDegreeOfEstablishmentValues();
		Set<String> keys = vocabulary.keySet();
		Iterator<String> i = keys.iterator();
		while (i.hasNext()) {
			degreeOfEstablishment = i.next();
			if (MetadataSingleton.getInstance().getDegreeOfEstablishmentTerms().containsKey(degreeOfEstablishment)) {
				result = DwCMetadataDQ.amendmentDegreeofestablishmentStandardized(degreeOfEstablishment, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
				assertNull(result.getValue());
				assertNotNull(result.getComment());
			} else {
				String match = MetadataSingleton.getInstance().getDegreeOfEstablishmentValues()
						.get(degreeOfEstablishment);
				result = DwCMetadataDQ.amendmentDegreeofestablishmentStandardized(degreeOfEstablishment, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
				assertEquals(match, result.getValue().getObject().get("dwc:degreeOfEstablishment"));
				assertNotNull(result.getComment());

				if (degreeOfEstablishment.equals(degreeOfEstablishment.toLowerCase())) {
					degreeOfEstablishment = degreeOfEstablishment.toUpperCase();
				} else {
					degreeOfEstablishment = " " + degreeOfEstablishment.toLowerCase();
				}
				result = DwCMetadataDQ.amendmentDegreeofestablishmentStandardized(degreeOfEstablishment, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
				assertEquals(match, result.getValue().getObject().get("dwc:degreeOfEstablishment"));
				assertNotNull(result.getComment());
			}
		}
	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationPreparationsNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationPreparationsNotempty() {

		String preparations = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationPreparationsNotempty(preparations);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		preparations = "";
		result = DwCMetadataDQ.validationPreparationsNotempty(preparations);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationRecordedbyNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationRecordedbyNotempty() {

		String recordedBy = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationRecordedbyNotempty(recordedBy);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		recordedBy = "";
		result = DwCMetadataDQ.validationRecordedbyNotempty(recordedBy);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationIndividualcountNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationIndividualcountNotempty() {

		String individualCount = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationIndividualcountNotempty(individualCount);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		individualCount = "1";
		result = DwCMetadataDQ.validationIndividualcountNotempty(individualCount);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		individualCount = "";
		result = DwCMetadataDQ.validationIndividualcountNotempty(individualCount);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationDispositionNotempty(java.lang.String)}.
	 */
	@Test
	public void testValidationDispositionNotempty() {

		String disposition = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationDispositionNotempty(disposition);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		disposition = "";
		result = DwCMetadataDQ.validationDispositionNotempty(disposition);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationLifestageStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationLifestageStandard() {
		String lifeStage = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationLifestageStandard(lifeStage, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		lifeStage = "";
		result = DwCMetadataDQ.validationLifestageStandard(lifeStage, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNotNull(result.getComment());

		lifeStage = "Larva";
		result = DwCMetadataDQ.validationLifestageStandard(lifeStage, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		lifeStage = "larva";
		result = DwCMetadataDQ.validationLifestageStandard(lifeStage, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		Map<String, List<String>> vocabulary = MetadataSingleton.getInstance().getLifeStageTerms();
		Set<String> keys = vocabulary.keySet();
		Iterator<String> i = keys.iterator();
		while (i.hasNext()) {
			lifeStage = i.next();
			result = DwCMetadataDQ.validationLifestageStandard(lifeStage, null);
			logger.debug(result.getComment());
			assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
			assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
			assertNotNull(result.getComment());

			if (lifeStage.equals(lifeStage.toLowerCase())) {
				lifeStage = lifeStage.toUpperCase();
				result = DwCMetadataDQ.validationLifestageStandard(lifeStage, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
				assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
				assertNotNull(result.getComment());
			} else {
				lifeStage = lifeStage.toLowerCase();
				result = DwCMetadataDQ.validationLifestageStandard(lifeStage, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
				assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
				assertNotNull(result.getComment());
			}
		}

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationPathwayStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationPathwayStandard() {
		String pathway = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationPathwayStandard(pathway,
				"GBIF Pathway Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		pathway = "";
		result = DwCMetadataDQ.validationPathwayStandard(pathway, "GBIF Pathway Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());

		pathway = "transportStowaway";
		result = DwCMetadataDQ.validationPathwayStandard(pathway, "GBIF Pathway Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		pathway = "contaminateBait";
		result = DwCMetadataDQ.validationPathwayStandard(pathway, "GBIF Pathway Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		pathway = "contaminantNursery";
		result = DwCMetadataDQ.validationPathwayStandard(pathway, "GBIF Pathway Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		pathway = "otherEscape";
		result = DwCMetadataDQ.validationPathwayStandard(pathway, "GBIF Pathway Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		pathway = "corridorAndDispersal";
		result = DwCMetadataDQ.validationPathwayStandard(pathway, "GBIF Pathway Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentPathwayStandardized(java.lang.String, java.lang.String)}.
	 */
	@Test
	public void testAmendmentPathwayStandardized() {

		String pathway = "";
		DQResponse<AmendmentValue> result = DwCMetadataDQ.amendmentPathwayStandardized(pathway, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		pathway = "foo";
		result = DwCMetadataDQ.amendmentPathwayStandardized(pathway, "https://invalid/invalidauthority");
		logger.debug(result.getComment());
		assertEquals(ResultState.EXTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		Map<String, String> vocabulary = MetadataSingleton.getInstance().getPathwayValues();
		Set<String> keys = vocabulary.keySet();
		Iterator<String> i = keys.iterator();
		while (i.hasNext()) {
			pathway = i.next();
			if (MetadataSingleton.getInstance().getPathwayTerms().containsKey(pathway)) {
				result = DwCMetadataDQ.amendmentPathwayStandardized(pathway, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
				assertNull(result.getValue());
				assertNotNull(result.getComment());
			} else {
				String match = MetadataSingleton.getInstance().getPathwayValues().get(pathway);
				result = DwCMetadataDQ.amendmentPathwayStandardized(pathway, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
				assertEquals(match, result.getValue().getObject().get("dwc:pathway"));
				assertNotNull(result.getComment());

				if (pathway.equals(pathway.toLowerCase())) {
					pathway = pathway.toUpperCase();
				} else {
					pathway = " " + pathway.toLowerCase();
				}
				result = DwCMetadataDQ.amendmentPathwayStandardized(pathway, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
				assertEquals(match, result.getValue().getObject().get("dwc:pathway"));
				assertNotNull(result.getComment());
			}
		}

		// case, spaces, hyphens and underscores are ignored (BDQ validation data dataID 1347)
		result = DwCMetadataDQ.amendmentPathwayStandardized("transport stowaway", null);
		assertEquals(result.getComment(), ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals("transportStowaway", result.getValue().getObject().get("dwc:pathway"));
		result = DwCMetadataDQ.amendmentPathwayStandardized("Hull_fouling", null);
		assertEquals(result.getComment(), ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals("hullFouling", result.getValue().getObject().get("dwc:pathway"));
		result = DwCMetadataDQ.amendmentPathwayStandardized("escapeee", null);
		assertEquals(result.getComment(), ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationOccurrenceidStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationOccurrenceidStandard() {
		// Specification
		// INTERNAL_PREREQUISITES_NOT_MET if dwc:ocurrenceID is EMPTY; COMPLIANT if (1)
		// dwc:occurrenceID is a validly formed LSID, or (2) dwc:occurrenceID is a
		// validly formed URN with at least NID and NSS present, or (3) dwc:occurrenceID
		// is in the form scope:value, or (4) dwc:occurrenceID is a validly formed URI
		// with host and path where path consists of more than just "/"; otherwise
		// NOT_COMPLIANT.

		String occurrenceID = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQDefaults.validationOccurrenceidStandard(occurrenceID);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		occurrenceID = "";
		result = DwCMetadataDQDefaults.validationOccurrenceidStandard(occurrenceID);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());

		occurrenceID = "https://creativecommons.org/licenses/by-sa/4.0/";
		result = DwCMetadataDQDefaults.validationOccurrenceidStandard(occurrenceID);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		occurrenceID = "urn:catalog:MCZ:Orn:1";
		result = DwCMetadataDQDefaults.validationOccurrenceidStandard(occurrenceID);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		occurrenceID = "scope:121415";
		result = DwCMetadataDQDefaults.validationOccurrenceidStandard(occurrenceID);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		occurrenceID = "urn:lsid:marinespecies.org:taxname:137205";
		result = DwCMetadataDQDefaults.validationOccurrenceidStandard(occurrenceID);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		occurrenceID = "urn:uuid:32803335-d5eb-4e5c-ab2e-8a451ae8e23a";
		result = DwCMetadataDQDefaults.validationOccurrenceidStandard(occurrenceID);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentOccurrencestatusAssumeddefault(java.lang.String)}.
	 */
	@Test
	public void testAmendmentOccurrencestatusAssumeddefault() {
		// FILLED_IN the value of dwc:occurrenceStatus using the Parameter
		// value if dwc:occurrence.Status, dwc:individualCount and
		// dwc:organismQuantity are EMPTY; otherwise NOT_AMENDED dwc:occurrenceStatus
		// default = "present"
		String occurrenceStatus = "";
		String individualCount = "1";
		String organismQuantity = "";
		DQResponse<AmendmentValue> result = DwCMetadataDQ.amendmentOccurrencestatusAssumeddefault(occurrenceStatus,
				individualCount, organismQuantity, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		occurrenceStatus = "";
		individualCount = "";
		organismQuantity = "";
		result = DwCMetadataDQ.amendmentOccurrencestatusAssumeddefault(occurrenceStatus, individualCount,
				organismQuantity, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.FILLED_IN.getLabel(), result.getResultState().getLabel());
		assertNotNull(result.getValue());
		assertEquals("present", result.getValue().getObject().get("dwc:occurrenceStatus"));
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentOccurrencestatusStandardized(java.lang.String)}.
	 */
	@Test
	public void testAmendmentOccurrencestatusStandardized() {
		String occurrenceStatus = "";
		DQResponse<AmendmentValue> result = DwCMetadataDQDefaults.amendmentOccurrencestatusStandardized(occurrenceStatus);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		occurrenceStatus = "1";
		result = DwCMetadataDQ.amendmentOccurrencestatusStandardized(occurrenceStatus,null);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertNotNull(result.getValue());
		assertEquals("present", result.getValue().getObject().get("dwc:occurrenceStatus"));
		assertNotNull(result.getComment());

		occurrenceStatus = " Present";
		result = DwCMetadataDQ.amendmentOccurrencestatusStandardized(occurrenceStatus,null);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertNotNull(result.getValue());
		assertEquals("present", result.getValue().getObject().get("dwc:occurrenceStatus"));
		assertNotNull(result.getComment());

		occurrenceStatus = "Presente";
		result = DwCMetadataDQ.amendmentOccurrencestatusStandardized(occurrenceStatus,null);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertNotNull(result.getValue());
		assertEquals("present", result.getValue().getObject().get("dwc:occurrenceStatus"));
		assertNotNull(result.getComment());
		
		occurrenceStatus = "0";
		result = DwCMetadataDQ.amendmentOccurrencestatusStandardized(occurrenceStatus,null);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertNotNull(result.getValue());
		assertEquals("absent", result.getValue().getObject().get("dwc:occurrenceStatus"));
		assertNotNull(result.getComment());

		occurrenceStatus = "abnsent";
		result = DwCMetadataDQ.amendmentOccurrencestatusStandardized(occurrenceStatus,null);
		logger.debug(result.getComment());
		assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());
		
		occurrenceStatus = "foo";
		result = DwCMetadataDQ.amendmentOccurrencestatusStandardized(occurrenceStatus,"https://invalid/invalidauthority");
		logger.debug(result.getComment());
		assertEquals(ResultState.EXTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationIndividualcountInteger(java.lang.String)}.
	 */
	@Test
	public void testvalidationIndivdualcountInteger() {
		String individualCount = "1";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationIndividualcountInteger(individualCount);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		individualCount = "foo";
		result = DwCMetadataDQ.validationIndividualcountInteger(individualCount);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		individualCount = "";
		result = DwCMetadataDQ.validationIndividualcountInteger(individualCount);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		individualCount = "1.1";
		result = DwCMetadataDQ.validationIndividualcountInteger(individualCount);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		individualCount = Integer.toString(Integer.MAX_VALUE);
		result = DwCMetadataDQ.validationIndividualcountInteger(individualCount);
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentEstablishmentMeansStandardized(java.lang.String, java.lang.String)}.
	 */
	@Test
	public void testAmendmentEstablishmentMeansStandardized() {

		String establishmentMeans = "";
		DQResponse<AmendmentValue> result = DwCMetadataDQ.amendmentEstablishmentmeansStandardized(establishmentMeans,
				null);
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		establishmentMeans = "alien";
		result = DwCMetadataDQ.amendmentEstablishmentmeansStandardized(establishmentMeans, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals(1,result.getValue().getObject().size());
		assertEquals("introduced", result.getValue().getObject().get("dwc:establishmentMeans"));
		assertNotNull(result.getComment());
				
		Map<String, String> vocabulary = MetadataSingleton.getInstance().getEstablishmentMeansValues();
		Set<String> keys = vocabulary.keySet();
		Iterator<String> i = keys.iterator();
		while (i.hasNext()) {
			establishmentMeans = i.next();
			if (MetadataSingleton.getInstance().getEstablishmentMeansTerms().containsKey(establishmentMeans)) {
				result = DwCMetadataDQ.amendmentEstablishmentmeansStandardized(establishmentMeans, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
				assertNull(result.getValue());
				assertNotNull(result.getComment());
			} else {
				String match = MetadataSingleton.getInstance().getEstablishmentMeansValues().get(establishmentMeans);
				result = DwCMetadataDQ.amendmentEstablishmentmeansStandardized(establishmentMeans, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
				assertEquals(match, result.getValue().getObject().get("dwc:establishmentMeans"));
				assertNotNull(result.getComment());

				if (establishmentMeans.equals(establishmentMeans.toLowerCase())) {
					establishmentMeans = establishmentMeans.toUpperCase();
				} else {
					establishmentMeans = " " + establishmentMeans.toLowerCase();
				}
				result = DwCMetadataDQ.amendmentEstablishmentmeansStandardized(establishmentMeans, null);
				logger.debug(result.getComment());
				assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
				assertEquals(match, result.getValue().getObject().get("dwc:establishmentMeans"));
				assertNotNull(result.getComment());
			}
		}
	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#validationEstablishmentmeansStandard(java.lang.String)}.
	 */
	@Test
	public void testValidationEstablishmentMeansStandard() {
		String establishmentMeans = "foo";
		DQResponse<ComplianceValue> result = DwCMetadataDQ.validationEstablishmentmeansStandard(establishmentMeans,
				"GBIF EstablishmentMeans Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		establishmentMeans = "";
		result = DwCMetadataDQ.validationEstablishmentmeansStandard(establishmentMeans,
				"GBIF EstablishmentMeans Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());

		establishmentMeans = "foo";
		result = DwCMetadataDQ.validationEstablishmentmeansStandard(establishmentMeans,
				"https://invalid/invalidservice");
		logger.debug(result.getComment());
		assertEquals(ResultState.EXTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());

		establishmentMeans = "introduced";
		result = DwCMetadataDQ.validationEstablishmentmeansStandard(establishmentMeans,
				"GBIF EstablishmentMeans Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		establishmentMeans = "Introducida"; // es translation label
		result = DwCMetadataDQ.validationEstablishmentmeansStandard(establishmentMeans,
				"GBIF EstablishmentMeans Vocabulary");
		logger.debug(result.getComment());
		assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
		assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
		assertNotNull(result.getComment());

		Map<String, List<String>> vocabulary = MetadataSingleton.getInstance().getEstablishmentMeansTerms();
		Set<String> keys = vocabulary.keySet();
		Iterator<String> i = keys.iterator();
		while (i.hasNext()) {
			establishmentMeans = i.next();
			result = DwCMetadataDQ.validationEstablishmentmeansStandard(establishmentMeans,
					"GBIF EstablishmentMeans Vocabulary");
			logger.debug(result.getComment());
			assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
			assertEquals(ComplianceValue.COMPLIANT.getLabel(), result.getValue().getLabel());
			assertNotNull(result.getComment());

			if (establishmentMeans.equals(establishmentMeans.toLowerCase())) {
				establishmentMeans = establishmentMeans.toUpperCase();
				result = DwCMetadataDQ.validationEstablishmentmeansStandard(establishmentMeans,
						"GBIF EstablishmentMeans Vocabulary");
				logger.debug(result.getComment());
				assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
				assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
				assertNotNull(result.getComment());
			} else {
				establishmentMeans = establishmentMeans.toLowerCase();
				result = DwCMetadataDQ.validationEstablishmentmeansStandard(establishmentMeans,
						"GBIF EstablishmentMeans Vocabulary");
				logger.debug(result.getComment());
				assertEquals(ResultState.RUN_HAS_RESULT.getLabel(), result.getResultState().getLabel());
				assertEquals(ComplianceValue.NOT_COMPLIANT.getLabel(), result.getValue().getLabel());
				assertNotNull(result.getComment());
			}
		}

	}

	/**
	 * Test method for
	 * {@link org.filteredpush.qc.metadata.DwCMetadataDQ#amendmentLicenseStandardized(java.lang.String)}.
	 */
	@Test
	public void testAmendmentLicenseStandardized() {
		// EXTERNAL_PREREQUISITES_NOT_MET if the bdqval:sourceAuthority is not available;
		// AMENDED value of dcterms:license if it could be unambiguously interpreted as
		// a value in bdqval:sourceAuthority; otherwise NOT_AMENDED.

		String license = "";
		DQResponse<AmendmentValue> result = DwCMetadataDQ.amendmentLicenseStandardized(license, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		license = "foo";
		result = DwCMetadataDQ.amendmentLicenseStandardized(license, "https://invalid/invalidauthority");
		logger.debug(result.getComment());
		assertEquals(ResultState.EXTERNAL_PREREQUISITES_NOT_MET.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertFalse(result.getComment().trim().isEmpty());

		license = "http://creativecommons.org/publicdomain/zero/1.0/legalcode";
		result = DwCMetadataDQ.amendmentLicenseStandardized(license, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.NOT_AMENDED.getLabel(), result.getResultState().getLabel());
		assertNull(result.getValue());
		assertNotNull(result.getComment());

		license = "CC-BY";
		result = DwCMetadataDQ.amendmentLicenseStandardized(license, null);
		logger.debug(result.getComment());
		assertEquals(ResultState.AMENDED.getLabel(), result.getResultState().getLabel());
		assertEquals("https://creativecommons.org/licenses/by/4.0/legalcode",
				result.getValue().getObject().get("dcterms:license"));
		assertNotNull(result.getComment());

	}

	private static DQResponse<ComplianceValue> validationResponse(ResultState state, ComplianceValue value) {
		DQResponse<ComplianceValue> response = new DQResponse<ComplianceValue>();
		response.setResultState(state);
		response.setValue(value);
		return response;
	}

	private static DQResponse<AmendmentValue> amendmentResponse(ResultState state) {
		DQResponse<AmendmentValue> response = new DQResponse<AmendmentValue>();
		response.setResultState(state);
		response.setValue(new AmendmentValue(new java.util.HashMap<String,String>()));
		return response;
	}

	private static List<DQResponse<ComplianceValue>> validationResponses() {
		List<DQResponse<ComplianceValue>> responses = new ArrayList<DQResponse<ComplianceValue>>();
		responses.add(validationResponse(ResultState.RUN_HAS_RESULT, ComplianceValue.COMPLIANT));
		responses.add(validationResponse(ResultState.RUN_HAS_RESULT, ComplianceValue.COMPLIANT));
		responses.add(validationResponse(ResultState.RUN_HAS_RESULT, ComplianceValue.NOT_COMPLIANT));
		responses.add(validationResponse(ResultState.INTERNAL_PREREQUISITES_NOT_MET, null));
		responses.add(validationResponse(ResultState.EXTERNAL_PREREQUISITES_NOT_MET, null));
		responses.add(validationResponse(ResultState.NOT_RUN, null));
		responses.add(null);
		return responses;
	}

	@Test
	public void testMeasureValidationtestsCompliant() {
		DQResponse<NumericalValue> result = DwCMetadataDQ.measureValidationtestsCompliant(validationResponses());
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(2L, result.getValue().getObject().longValue());
		assertEquals("2 of 5 Tests run on the record had Response.result=COMPLIANT.", result.getComment());
	}

	@Test
	public void testMeasureValidationtestsNotcompliant() {
		DQResponse<NumericalValue> result = DwCMetadataDQ.measureValidationtestsNotcompliant(validationResponses());
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(1L, result.getValue().getObject().longValue());
	}

	@Test
	public void testMeasureValidationtestsPrerequisitesnotmet() {
		DQResponse<NumericalValue> result = DwCMetadataDQ.measureValidationtestsPrerequisitesnotmet(validationResponses());
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(2L, result.getValue().getObject().longValue());
	}

	@Test
	public void testMeasureAmendmentsProposed() {
		List<DQResponse<AmendmentValue>> responses = new ArrayList<DQResponse<AmendmentValue>>();
		responses.add(amendmentResponse(ResultState.AMENDED));
		responses.add(amendmentResponse(ResultState.FILLED_IN));
		responses.add(amendmentResponse(ResultState.NOT_AMENDED));
		responses.add(amendmentResponse(ResultState.INTERNAL_PREREQUISITES_NOT_MET));
		DQResponse<NumericalValue> result = DwCMetadataDQ.measureAmendmentsProposed(responses);
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(2L, result.getValue().getObject().longValue());
		assertEquals("2 of 4 Tests run on the record had Response.status=AMENDED or FILLED_IN.", result.getComment());
	}

	@Test
	public void testCountingMeasuresWithNoTestsRun() {
		// If no Tests of the counted type were run on the record, the result is 0.
		assertEquals(0L, DwCMetadataDQ.measureValidationtestsCompliant(new ArrayList<DQResponse<ComplianceValue>>()).getValue().getObject().longValue());
		assertEquals(0L, DwCMetadataDQ.measureValidationtestsNotcompliant(null).getValue().getObject().longValue());
		DQResponse<NumericalValue> result = DwCMetadataDQ.measureAmendmentsProposed(null);
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(0L, result.getValue().getObject().longValue());
	}


	@Test
	public void testIssueAnnotationNotempty() throws Exception {
		// No annotation system to query: W3C Web Annotation (a data model, the default before 2026-12-12)
		// or a value that is not an http(s) IRI.
		DQResponse<IssueValue> result = DwCMetadataDQ.issueAnnotationNotempty("https://example.org/bdq/test/occurrence/1", "W3C Web Annotation", null);
		assertEquals(ResultState.EXTERNAL_PREREQUISITES_NOT_MET, result.getResultState());
		assertNull(result.getValue());
		assertTrue(result.getComment().contains("W3C Web Annotation"));
		result = DwCMetadataDQ.issueAnnotationNotempty("https://example.org/bdq/test/occurrence/1", "some annotation store", null);
		assertEquals(ResultState.EXTERNAL_PREREQUISITES_NOT_MET, result.getResultState());

		// A static annotation collection, as in the Test validation data's fixture, served locally.
		String fixture = "{\"@context\": \"http://www.w3.org/ns/anno.jsonld\", \"type\": \"AnnotationCollection\", \"total\": 1, "
				+ "\"first\": {\"type\": \"AnnotationPage\", \"items\": [{\"type\": \"Annotation\", \"motivation\": \"commenting\", "
				+ "\"body\": {\"type\": \"TextualBody\", \"value\": \"dwc:locality does not match dwc:decimalLatitude\"}, "
				+ "\"target\": \"https://example.org/bdq/test/occurrence/1\"}]}}";
		com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new java.net.InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/fixture.jsonld", exchange -> {
			byte[] body = fixture.getBytes(java.nio.charset.StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/ld+json");
			exchange.sendResponseHeaders(200, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		server.start();
		try {
			String system = "http://127.0.0.1:" + server.getAddress().getPort() + "/fixture.jsonld";
			result = DwCMetadataDQ.issueAnnotationNotempty("https://example.org/bdq/test/occurrence/1", system, null);
			assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
			assertEquals(IssueValue.POTENTIAL_ISSUE, result.getValue());
			result = DwCMetadataDQ.issueAnnotationNotempty("https://example.org/bdq/test/occurrence/2", system, null);
			assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
			assertEquals(IssueValue.NOT_ISSUE, result.getValue());
			result = DwCMetadataDQ.issueAnnotationNotempty("https://example.org/bdq/test/occurrence/10", system, null);
			assertEquals(IssueValue.NOT_ISSUE, result.getValue());
			// An empty target: INTERNAL_PREREQUISITES_NOT_MET (2026-12-12).
			result = DwCMetadataDQ.issueAnnotationNotempty("  ", system, null);
			assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET, result.getResultState());
			assertNull(result.getValue());
			// An annotation system that cannot be read.
			result = DwCMetadataDQ.issueAnnotationNotempty("https://example.org/bdq/test/occurrence/1",
					"http://127.0.0.1:" + server.getAddress().getPort() + "/missing", null);
			assertEquals(ResultState.EXTERNAL_PREREQUISITES_NOT_MET, result.getResultState());
		} finally {
			server.stop(0);
		}
	}

	@Test
	public void testAnnotationSystemTargets() throws Exception {
		// Targets given as an IRI, a list, a specific resource (source), or an external resource (id).
		java.util.Set<String> targets = new java.util.HashSet<String>();
		Object page = org.filteredpush.qc.metadata.util.AnnotationSystem.parse("{\"type\": \"AnnotationPage\", \"items\": ["
				+ "{\"type\": \"Annotation\", \"target\": \"https://example.org/a\"},"
				+ "{\"type\": \"Annotation\", \"target\": [\"https://example.org/b\", {\"source\": \"https://example.org/c\", \"selector\": {}}]},"
				+ "{\"type\": \"Annotation\", \"target\": {\"id\": \"https://example.org/d\", \"type\": \"Dataset\"}}],"
				+ "\"next\": \"https://example.org/page2\"}");
		Object next = org.filteredpush.qc.metadata.util.AnnotationSystem.collectTargets(page, targets);
		assertEquals("https://example.org/page2", next);
		assertEquals(new java.util.HashSet<String>(java.util.Arrays.asList("https://example.org/a", "https://example.org/b",
				"https://example.org/c", "https://example.org/d")), targets);
	}

	@Test
	public void testAnnoSysOffline() throws Exception {
		// Selecting AnnoSys as the bdqval:annotationSystem.
		assertTrue(org.filteredpush.qc.metadata.util.AnnoSys.isAnnoSys("AnnoSys"));
		assertTrue(org.filteredpush.qc.metadata.util.AnnoSys.isAnnoSys(" annosys "));
		assertTrue(org.filteredpush.qc.metadata.util.AnnoSys.isAnnoSys("https://annosys.bgbm.fu-berlin.de/AnnoSys"));
		assertTrue(org.filteredpush.qc.metadata.util.AnnoSys.isAnnoSys("http://annosys.bgbm.fu-berlin.de/AnnoSys/ "));
		assertFalse(org.filteredpush.qc.metadata.util.AnnoSys.isAnnoSys("W3C Web Annotation"));
		assertFalse(org.filteredpush.qc.metadata.util.AnnoSys.isAnnoSys("https://example.org/annotations"));
		// Darwin Core triplets from GBIF occurrences: complete and distinct only.
		Object occurrences = org.filteredpush.qc.metadata.util.AnnotationSystem.parse("[" 
				+ "{\"institutionCode\": \"B\", \"collectionCode\": \"Herbarium Berolinense\", \"catalogNumber\": \"B -W 20363 -01 0\"},"
				+ "{\"institutionCode\": \"B\", \"collectionCode\": \"Herbarium Berolinense\", \"catalogNumber\": \"B -W 20363 -01 0\"},"
				+ "{\"institutionCode\": \"MCZ\", \"catalogNumber\": \"421663\"}]");
		java.util.List<org.filteredpush.qc.metadata.util.AnnoSys.Triplet> triplets =
				org.filteredpush.qc.metadata.util.AnnoSys.triplets((java.util.List<?>) occurrences);
		assertEquals(1, triplets.size());
		assertEquals("B:Herbarium Berolinense:B -W 20363 -01 0", triplets.get(0).toString());
		// AnnoSys record annotations responses.
		org.filteredpush.qc.metadata.util.AnnoSys.RecordAnnotations annotations = org.filteredpush.qc.metadata.util.AnnoSys.recordAnnotations(
				org.filteredpush.qc.metadata.util.AnnotationSystem.parse("{\"record\": \"https://annosys.bgbm.fu-berlin.de/AnnoSys/repository/a02d47b2-c757-11f1-b524-cbca14362e3e\", \"hasAnnotation\": true, \"size\": 1, \"annotations\": []}"));
		assertTrue(annotations.hasAnnotation);
		assertEquals(1L, annotations.size);
		annotations = org.filteredpush.qc.metadata.util.AnnoSys.recordAnnotations(
				org.filteredpush.qc.metadata.util.AnnotationSystem.parse("{\"record\": \"not found\", \"hasAnnotation\": false, \"size\": 0, \"annotations\": []}"));
		assertFalse(annotations.hasAnnotation);
	}

	@Test
	public void testIssueAnnotationNotemptyAnnoSys() {
		// Live: GBIF and AnnoSys (BGBM). Skipped if either cannot be reached.  AnnoSys is the default
		// bdqval:annotationSystem (2026-12-12), so the cases from the Test validation data (dataID in
		// parentheses) are run with the default.
		String annosys = null;
		DQResponse<IssueValue> result = DwCMetadataDQ.issueAnnotationNotempty("https://herbarium.bgbm.org/object/BW20363010", annosys, null);
		org.junit.Assume.assumeTrue("GBIF or AnnoSys not reachable: " + result.getComment(),
				result.getResultState() != ResultState.EXTERNAL_PREREQUISITES_NOT_MET);
		// (69) A Berlin herbarium specimen (Humboldt & Bonpland, Cartagena) with a determination annotation in AnnoSys;
		// dwc:occurrenceID is the IRI, GBIF gives the triplet B / Herbarium Berolinense / B -W 20363 -01 0.
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(IssueValue.POTENTIAL_ISSUE, result.getValue());
		// (70) A bird specimen of the Smithsonian NMNH (USNM / BIRDS / USNM 666781), dwc:occurrenceID an ARK IRI: not annotated.
		result = DwCMetadataDQ.issueAnnotationNotempty("http://n2t.net/ark:/65665/36af045d1-387d-4d04-86d5-5fb8c91bf950", annosys, null);
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(IssueValue.NOT_ISSUE, result.getValue());
		// (71) A mollusc specimen of the MCZ (MCZ / Mala / 421663), given by its GBIF occurrence IRI: not annotated.
		result = DwCMetadataDQ.issueAnnotationNotempty("https://www.gbif.org/occurrence/6083755302", annosys, null);
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(IssueValue.NOT_ISSUE, result.getValue());
		// (72) An IRI that no GBIF occurrence has: no triplet, so no annotations in AnnoSys reference it.
		result = DwCMetadataDQ.issueAnnotationNotempty("https://example.org/bdq/test/occurrence/no-such-record", annosys, null);
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(IssueValue.NOT_ISSUE, result.getValue());
		// An empty target (73) and a target of spaces (74): INTERNAL_PREREQUISITES_NOT_MET.
		result = DwCMetadataDQ.issueAnnotationNotempty("", annosys, null);
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET, result.getResultState());
		assertNull(result.getValue());
		result = DwCMetadataDQ.issueAnnotationNotempty("  ", annosys, null);
		assertEquals(ResultState.INTERNAL_PREREQUISITES_NOT_MET, result.getResultState());
		assertNull(result.getValue());
		// AnnoSys given explicitly, by name or base IRI, as the default.
		result = DwCMetadataDQ.issueAnnotationNotempty("https://herbarium.bgbm.org/object/BW20363010", "AnnoSys", null);
		assertEquals(IssueValue.POTENTIAL_ISSUE, result.getValue());
		result = DwCMetadataDQ.issueAnnotationNotempty("https://herbarium.bgbm.org/object/BW20363010", "https://annosys.bgbm.fu-berlin.de/AnnoSys", null);
		assertEquals(IssueValue.POTENTIAL_ISSUE, result.getValue());
		// A string serialization of null (76) is not empty, and no GBIF occurrence has it as dwc:occurrenceID.
		result = DwCMetadataDQ.issueAnnotationNotempty("null", annosys, null);
		assertEquals(ResultState.RUN_HAS_RESULT, result.getResultState());
		assertEquals(IssueValue.NOT_ISSUE, result.getValue());
		// "W3C Web Annotation" (77) names a data model, not an annotation system that can be queried.
		result = DwCMetadataDQ.issueAnnotationNotempty("https://herbarium.bgbm.org/object/BW20363010", "W3C Web Annotation", null);
		assertEquals(ResultState.EXTERNAL_PREREQUISITES_NOT_MET, result.getResultState());
		assertNull(result.getValue());
	}
}
