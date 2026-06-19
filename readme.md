# Rag structured data

## Reference docs

### LangChain4j
https://docs.langchain4j.dev/tutorials/spring-boot-integration/

### Ollama
https://hub.docker.com/r/ollama/ollama

### PgVector
https://github.com/pgvector/pgvector

## Getting started

Install ollama container
`docker run -d -v ollama:/root/.ollama -p 11434:11434 --name ollama ollama/ollama`

Pull the required LLM through the `ollama` container. This depends on the config in `application.properties`
 
Examples:
`docker exec -it ollama ollama pull phi4` _This is a big image and contains an advanced model_

`docker exec -it ollama ollama pull nomic-embed-text`


Configure pgVector database to persist vectors for embeddingStore.

Add this to the docker-compose file in unifly-services

**Disable cisp sim to free up port 8080**

```
  pgvectordb:
    image: pgvector/pgvector:pg18
    ports:
      - "54325:5432"
    environment:
      POSTGRES_USER: my_user
      POSTGRES_PASSWORD: my_password
      
      ...
      
    volumes:
      - pgvectordb:
```

Alternativly you can use an in memory store by swapping the Bean around in `EmbeddingStoreConfig`

Run the application:

`./mvnw spring-boot:run`

Visit portal on
`localhost:8080`


## Prompts and data ingestion

### Stream assistant

Stream assistant with Tooling allows the model to query the db with params derrived from the prompt.

Prompt
`create document for operation with name op_4`

Will yield something like

```
Operation Name: op_4

This operation has no specific geographical location (operation_geo and safetyzone_geo are null). The additional information field is empty.

The operation's geometry is represented by the 'geom' field, which contains a complex string of coordinates. However, without further context or tools to interpret this string, I'm unable to provide more specific details about the operation's location.

The operation's altitude limits are as follows:
- Lower Limit Altitude: 0 meters, referenced to Ground (GND) and measured in Meters (M).
- Upper Limit Altitude: 30 meters, also referenced to Ground (GND) and measured in Meters (M).

This operation appears to be confined within a 30 meter altitude range above the ground. The exact location remains unclear due to the complex geometry string.
```

### Data ingestion

Example prompts for data ingestion:
```
A new uas operation was created an hour ago with name Copter1, status initiated around Brussels.
A new uas operation was yesterday with name Copter2, status Activated around Antwerp.
A new uas operation was this morning with name Copter3, status Activated around Antwerp.
```

The Stream Assistant will now have context, visit the Assistant chat to verify with a prompt like:

```
what can you tell me about uas operations
```

Will yield:
```
Certainly! Here's a summary of the UAS operations based on the information provided:

1. **Recent Operation:**
    - **Status:** Activated
    - **Creation Time:** An hour ago
    - This operation is currently active, meaning it has been fully deployed and is operational.

2. **Copter3 Operation:**
    - **Status:** Initiated
    - **Creation Time:** Yesterday
    - The operation named "Copter3" was started but hasn't yet reached full activation. It's in the preparation or preliminary phase, possibly setting up necessary parameters
```

*TODO*
- 
- Structure the output data for more consistent output
- Ingest real data from postgres

### Interesting read:
https://tech-talk.the-experts.nl/langchain4j-rag-and-structured-outputs-513f9a7f0fb2


## Example with ingested structured data

Ingest the following prompt:
```
some uas operations in json array format

[
  {
    "id": 94683798,
    "state": 1,
    "unique_identifier": "2a860609-247e-4ec5-a0da-4d1514685aef",
    "version": 6,
    "created_by": "OPERATORE2E@UNIFLY.AERO",
    "created_on": "2024-10-28 06:13:14.000000",
    "modified_by": "OPERATORE2E@UNIFLY.AERO",
    "modified_on": "2024-10-28 06:13:40.000000",
    "end_time": "2024-10-28 06:17:12.331000",
    "request": null,
    "start_time": "2024-10-28 06:15:12.331000",
    "email": "operatore2e@unifly.aero",
    "first_name": "operator",
    "last_name": "e2e",
    "mobile_number": "+380938085581",
    "phone": null,
    "company_id": 63093074,
    "name": "excepting utOOo",
    "validation_result_id": 94683788,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E61000000100000005000000807B731EF4C01140A4518C6E5C934940807B731EF4C0114084ABA2C9AC9249404007BED20CCA114084ABA2C9AC9249404007BED20CCA1140A4518C6E5C934940807B731EF4C01140A4518C6E5C934940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 47,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "F",
    "meta_data": {"originalGeometry": {"type": "Polygon", "coordinates": [[[4.543315875270764, 51.052370052409884], [4.49998254413012, 51.052370052409884], [4.49998254413012, 51.027973774624996], [4.543315875270764, 51.027973774624996], [4.543315875270764, 51.052370052409884]]]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "f8f30348-427a-4580-a00d-23ee70ee91c9",
    "modified_by_uid": "f8f30348-427a-4580-a00d-23ee70ee91c9",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": "2024-10-28 06:13:40.814580",
    "cell_ids": [5171241298417418240, 5171241505649590272, 5171241710734278656, 5171252156094742528, 5171241109438857216, 5171241384316764160, 5171241216813039616, 5171241487395979264],
    "time_slot_status": "ENDED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": null,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "WITHDRAWN",
    "draft": false,
    "allowed_to_fly": false,
    "ended": true,
    "cancelled": true,
    "flow_process_instance_id": "b865605f-94f3-11ef-b7b6-5eb9ba93a3f7",
    "accepted_on": null,
    "ended_on": null,
    "acceptance_requested_on": "2024-10-28 06:13:20.963396",
    "emergency_status": null,
    "payload_weight": null,
    "operational_gross_weight": 1.282,
    "allowed_to_request_take_off": false,
    "approved": false,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  },
  {
    "id": 63090863,
    "state": 0,
    "unique_identifier": "f6890d59-7f97-406b-9656-d84604db066d",
    "version": 7,
    "created_by": "MICHAEL.SHCHERBAN@UNIFLY.AERO",
    "created_on": "2024-09-03 10:05:20.000000",
    "modified_by": "UniflyServices",
    "modified_on": "2024-09-03 11:05:11.000000",
    "end_time": "2024-09-03 11:05:00.000000",
    "request": null,
    "start_time": "2024-09-03 10:05:00.000000",
    "email": "michael.shcherban@unifly.aero",
    "first_name": "Michael",
    "last_name": "Shcherban",
    "mobile_number": "+32486523317",
    "phone": null,
    "company_id": 63090701,
    "name": "aaa",
    "validation_result_id": 63090853,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E610000001000000410000003ACFFC8DE094084028627526C3A54940A85FC164AB940840252E540CC3A549402FD197BE7694084081FE30BEC2A54940ACD24E1D439408408879CC3CC2A54940D3CB3100119408406AA46589C1A5494052FBCEE2E093084095D0B6A5C0A549402DCEC63BB3930840FD58F193BFA549400C60A77B88930840FD39B856BEA54940C4F5D60B61930840F09019F1BCA54940B41E904D3D930840B1138766BBA54940B1FDF1981D9308409292CDBAB9A54940AF08273C02930840AA990BF2B7A549409256A47AEB920840B548A710B6A549403056838CD99208406D7A431BB4A549403588F79DCC9208404756B416B2A549406090E1CEC49208409C68F307B0A5494065AA8032C2920840B45E13F4ADA549408E4343CFC4920840F08433E0ABA54940662DB79ECC920840D62573D1A9A549400090998DD992084032E9E4CCA7A54940D373067CEB920840795282D7A5A54940A56DC73D02930840277D1FF6A3A54940E3A9C09A1D9308405F355F2DA2A54940624A7B4F3D930840378AA781A0A54940D6C0CB0D61930840B8F516F79EA54940BB8B927D889308406A357A919DA549405E7A953DB393084062EC42549CA5494047606FE4E0930840E9257F429BA5494016E9930111940840B6CDD15E9AA549407A0C651E4394084029306CAB99A54940607657BF76940840B392082A99A54940D5122365AB9408409EF1E5DB98A549403ACFFC8DE0940840BEEDC4C198A54940A08BD6B6159508409EF1E5DB98A549401528A25C4A950840B392082A99A54940FA9194FD7D95084029306CAB99A549405EB5651AB0950840B6CDD15E9AA549402E3E8A37E0950840E9257F429BA54940172464DE0D96084062EC42549CA54940BA12679E389608406A357A919DA549409FDD2D0E60960840B8F516F79EA5494012547ECC83960840378AA781A0A5494092F43881A39608405F355F2DA2A54940D03032DEBE960840277D1FF6A3A54940A22AF39FD5960840795282D7A5A54940750E608EE796084032E9E4CCA7A549400E71427DF4960840D62573D1A9A54940E75AB64CFC960840F08433E0ABA5494010F478E9FE960840B45E13F4ADA54940150E184DFC9608409C68F307B0A549404016027EF49608404756B416B2A549404348768FE79608406D7A431BB4A54940E24755A1D5960840B548A710B6A54940C595D2DFBE960840AA990BF2B7A54940C3A00783A39608409292CDBAB9A54940C17F69CE83960840B1138766BBA54940B0A8221060960840F09019F1BCA54940693E52A038960840FD39B856BEA5494048D032E00D960840FD58F193BFA5494023A32A39E095084095D0B6A5C0A54940A0D2C71BB09508406AA46589C1A54940C9CBAAFE7D9508408879CC3CC2A5494046CD615D4A95084081FE30BEC2A54940CD3E38B715950840252E540CC3A549403ACFFC8DE094084028627526C3A54940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 10,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "M",
    "meta_data": {"originalGeometry": {"type": "Circle", "radius": 71.92883818343343, "properties": {"radius_units": "m"}, "coordinates": [3.072693928983339, 51.29437114165913]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "650e3ab8-53c0-4c6f-ab36-e953eaec4310",
    "modified_by_uid": "650e3ab8-53c0-4c6f-ab36-e953eaec4310",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": null,
    "cell_ids": [5178201327280324608, 5178201464719278080, 5171070599237206016, 5178201383114899456, 5171070478978121728, 5178201391704834048, 5178201361640062976, 5178201297215553536],
    "time_slot_status": "ENDED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": 199041,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "WITHDRAWN",
    "draft": false,
    "allowed_to_fly": false,
    "ended": true,
    "cancelled": true,
    "flow_process_instance_id": "06fcb112-69dc-11ef-b66c-3a7df2270ee1",
    "accepted_on": null,
    "ended_on": null,
    "acceptance_requested_on": "2024-09-03 10:05:26.579420",
    "emergency_status": null,
    "payload_weight": 0,
    "operational_gross_weight": 1.5,
    "allowed_to_request_take_off": false,
    "approved": false,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  },
  {
    "id": 63090869,
    "state": 0,
    "unique_identifier": "2cc26cc4-3d9c-4962-9337-2a40f358a0fb",
    "version": 9,
    "created_by": "MICHAEL.SHCHERBAN@UNIFLY.AERO",
    "created_on": "2024-09-03 12:37:36.000000",
    "modified_by": "UniflyServices",
    "modified_on": "2024-09-03 13:34:42.000000",
    "end_time": "2024-09-03 13:34:00.000000",
    "request": null,
    "start_time": "2024-09-03 12:38:00.000000",
    "email": "michael.shcherban@unifly.aero",
    "first_name": "Michael",
    "last_name": "Shcherban",
    "mobile_number": "+32486523317",
    "phone": null,
    "company_id": 63090701,
    "name": "aaa",
    "validation_result_id": 63090859,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E61000000100000041000000B90F3E9FA844194068F56195C6C749404AA825BE6B44194041C3E159C6C7494012C328732F44194030E2F3A7C5C74940E9A9F052F443194086084F81C4C7494000C845EFBA43194087B3C9E8C2C749401F1FA8D583431940932753E2C0C74940EC4FF28D4F431940F4BBE972BEC74940CE920A991E4319401F8A8EA0BBC7494025DCA46FF1421940D49E3672B8C74940583C1981C8421940C3D1B9EFB4C74940BE595132A4421940E46DBF21B1C749406FA9CFDC844219407CDAA811ADC749401BCCD2CD6A42194042797AC9A8C74940962E974556421940D6F2C253A4C749409FC2B87647421940782E81BB9FC749406455B6853E4219403B35090C9BC74940D0B597883B4219407B43E85096C749402487B7863E421940B54DC89591C74940DE43B17847421940B83E53E68CC74940089C7348564219403436164E88C74940300077D16A421940A70E65D883C749402FD117E184421940A6703E907FC7494043551337A442194074B830807BC74940303D2686C8421940A7F03FB277C74940D631CB74F1421940F721CD2F74C74940A793179E1E4319400E357F0171C74940714BB4924F4319404A9F2D2F6EC74940DF46F0D983431940E10ECDBF6BC7494014FCE9F2BA43194027465EB969C749405B17CD55F44319400650DF2068C74940514421752F44194037323FFA66C749400BDA26BF6B441940653B544866C74940B90F3E9FA84419403A05D50C66C749406745557FE5441940653B544866C7494020DB5AC92145194037323FFA66C749401608AFE85C4519400650DF2068C749405D23924B9645194027465EB969C7494093D88B64CD451940E10ECDBF6BC7494000D4C7AB014619404A9F2D2F6EC74940CB8B64A0324619400E357F0171C749409BEDB0C95F461940F721CD2F74C7494041E255B888461940A7F03FB277C749402ECA6807AD46194074B830807BC74940434E645DCC461940A6703E907FC74940431F056DE6461940A70E65D883C74940698308F6FA4619403436164E88C7494094DBCAC509471940B83E53E68CC749404E98C4B712471940B54DC89591C74940A169E4B5154719407B43E85096C749400DCAC5B8124719403B35090C9BC74940D25CC3C709471940782E81BB9FC74940DBF0E4F8FA461940D6F2C253A4C749405653A970E646194042797AC9A8C749400376AC61CC4619407CDAA811ADC74940B3C52A0CAD461940E46DBF21B1C7494019E362BD88461940C3D1B9EFB4C749404C43D7CE5F461940D49E3672B8C74940A38C71A5324619401F8A8EA0BBC7494085CF89B001461940F4BBE972BEC749405300D468CD451940932753E2C0C749407157364F9645194087B3C9E8C2C7494089758BEB5C45194086084F81C4C749405F5C53CB2145194030E2F3A7C5C7494028775680E544194041C3E159C6C74940B90F3E9FA844194068F56195C6C74940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 10,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "M",
    "meta_data": {"originalGeometry": {"type": "Circle", "radius": 163.78844023069962, "properties": {"radius_units": "m"}, "coordinates": [6.317049492037704, 51.559274805472]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "650e3ab8-53c0-4c6f-ab36-e953eaec4310",
    "modified_by_uid": "650e3ab8-53c0-4c6f-ab36-e953eaec4310",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": null,
    "cell_ids": [5172209173592539136, 5172209448470446080, 5172209165002604544, 5172209229427113984, 5172209146748993536, 5172209555844628480, 5172209195067375616, 5172209469945282560],
    "time_slot_status": "ENDED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": 199041,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "WITHDRAWN",
    "draft": false,
    "allowed_to_fly": false,
    "ended": true,
    "cancelled": true,
    "flow_process_instance_id": "4f75f58e-69f1-11ef-b66c-3a7df2270ee1",
    "accepted_on": "2024-09-03 12:40:27.434046",
    "ended_on": null,
    "acceptance_requested_on": "2024-09-03 12:39:01.939158",
    "emergency_status": null,
    "payload_weight": 0,
    "operational_gross_weight": 1.5,
    "allowed_to_request_take_off": false,
    "approved": false,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  },
  {
    "id": 63091072,
    "state": 0,
    "unique_identifier": "d56e836c-1458-4ba1-ac6c-53683a82d3eb",
    "version": 9,
    "created_by": "MICHAEL.SHCHERBAN@UNIFLY.AERO",
    "created_on": "2024-09-03 13:04:59.000000",
    "modified_by": "UniflyServices",
    "modified_on": "2024-09-03 14:05:58.000000",
    "end_time": "2024-09-03 14:05:00.000000",
    "request": null,
    "start_time": "2024-09-03 13:05:00.000000",
    "email": "michael.shcherban@unifly.aero",
    "first_name": "Michael",
    "last_name": "Shcherban",
    "mobile_number": "+32486523317",
    "phone": null,
    "company_id": 63090701,
    "name": "nnn",
    "validation_result_id": 63091062,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E61000000100000041000000548551A5A1451940EDB2E25700C8494030B5C90E81451940BB82093800C8494010CC9AC8604519403678CCD8FFC749408D8F572241451940F263163BFFC74940476B086A22451940011E6C60FEC7494061056BEB0445194010C7E84AFDC74940C17A37EFE8441940FD9638FDFBC74940E50F6DBACE441940A045927AFAC749408D10A88DB6441940201EAFC6F8C74940EC8182A4A044194038D0C1E5F6C74940313001358D44194053166CDCF4C74940C4810E6F7C441940CE49B3AFF2C749407E58047C6E4419409F01F464F0C74940F923467E6344194001DAD401EEC749400A20EC905B4419409E85388CEBC74940249080C756441940AA4A2F0AE9C74940E79BCF2D55441940AD0FE881E6C749404343CAC756441940E61CA1F9E3C749403DB17C915B441940C5B79877E1C749400305187F63441940A1BEFD01DFC7494095780F7D6E441940526AE09EDCC74940F29C48707C4419408C5B2354DAC7494051345E368D441940AB186D27D8C749406105F5A5A0441940AC1F1A1ED6C7494043D6218FB6441940D7AE2F3DD4C749405B93DFBBCE44194067644F89D2C74940DF7E94F0E8441940F1D3AB06D1C749409020A5EC04451940832DFEB8CFC749405F8B136B22451940FC0F7DA3CEC749409770292341451940599DD4C8CDC74940445D2BC96045194053E41F2BCDC749405268130F81451940A0AFE3CBCCC74940548551A5A1451940A2C70AACCCC7494058A28F3BC2451940A0AFE3CBCCC7494064AD7781E245194053E41F2BCDC74940129A792702461940599DD4C8CDC749404A7F8FDF20461940FC0F7DA3CEC7494018EAFD5D3E461940832DFEB8CFC74940CA8B0E5A5A461940F1D3AB06D1C749404E77C38E7446194067644F89D2C74940673481BB8C461940D7AE2F3DD4C749404705AEA4A2461940AC1F1A1ED6C7494059D64414B6461940AB186D27D8C74940B66D5ADAC64619408C5B2354DAC74940149293CDD4461940526AE09EDCC74940A7058BCBDF461940A1BEFD01DFC749406B5926B9E7461940C5B79877E1C7494065C7D882EC461940E61CA1F9E3C74940C16ED31CEE461940AD0FE881E6C74940867A2283EC461940AA4A2F0AE9C74940A0EAB6B9E74619409E85388CEBC74940B0E65CCCDF46194001DAD401EEC749402BB29ECED44619409F01F464F0C74940E68894DBC6461940CE49B3AFF2C7494077DAA115B646194053166CDCF4C74940BC8820A6A246194038D0C1E5F6C749401BFAFABC8C461940201EAFC6F8C74940C3FA359074461940A045927AFAC74940E88F6B5B5A461940FD9638FDFBC749404805385F3E46194010C7E84AFDC74940619F9AE020461940011E6C60FEC749401B7B4B2802461940F263163BFFC74940993E0882E24519403678CCD8FFC749407955D93BC2451940BB82093800C84940548551A5A1451940EDB2E25700C84940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 11,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "M",
    "meta_data": {"originalGeometry": {"type": "Circle", "radius": 87.67075013947994, "properties": {"radius_units": "m"}, "coordinates": [6.3179994421964984, 51.56172203586408]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "650e3ab8-53c0-4c6f-ab36-e953eaec4310",
    "modified_by_uid": "650e3ab8-53c0-4c6f-ab36-e953eaec4310",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": null,
    "cell_ids": [5172209173592539136, 5172209448470446080, 5172209216542212096, 5172209555844628480, 5172209207952277504, 5172209469945282560, 5172209182182473728],
    "time_slot_status": "ENDED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": 199041,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "WITHDRAWN",
    "draft": false,
    "allowed_to_fly": false,
    "ended": true,
    "cancelled": true,
    "flow_process_instance_id": "2342350d-69f5-11ef-b66c-3a7df2270ee1",
    "accepted_on": "2024-09-03 13:05:54.245647",
    "ended_on": null,
    "acceptance_requested_on": "2024-09-03 13:05:21.860337",
    "emergency_status": null,
    "payload_weight": 0,
    "operational_gross_weight": 1.5,
    "allowed_to_request_take_off": false,
    "approved": false,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  },
  {
    "id": 222084716,
    "state": 1,
    "unique_identifier": "1da2420d-24e2-44dd-a053-a3c6e1573264",
    "version": 2,
    "created_by": "OPERATORE2E@UNIFLY.AERO",
    "created_on": "2025-02-21 02:51:54.000000",
    "modified_by": "OPERATORE2E@UNIFLY.AERO",
    "modified_on": "2025-02-21 02:51:55.000000",
    "end_time": "2025-02-21 02:55:53.314000",
    "request": null,
    "start_time": "2025-02-21 02:53:53.314000",
    "email": "operatore2e@unifly.aero",
    "first_name": "operator",
    "last_name": "e2e",
    "mobile_number": "+380938085581",
    "phone": null,
    "company_id": 63093074,
    "name": "carpool VJudc",
    "validation_result_id": 222084706,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E610000001000000050000003DD9F06EE13C134010E1BBEE9285494041A19E2B265F1340B07ED8B2D38549405E9395F0F36113406C6B4361F9834940A8A83FD2C54413404CF14305F18349403DD9F06EE13C134010E1BBEE92854940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 30,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "M",
    "meta_data": {"originalGeometry": {"type": "Polygon", "coordinates": [[[4.80945371003173, 51.04354652570521], [4.8429190459795, 51.045523029051196], [4.845657118920682, 51.03104797164892], [4.8171608783106095, 51.030792864012795], [4.80945371003173, 51.04354652570521]]]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "f8f30348-427a-4580-a00d-23ee70ee91c9",
    "modified_by_uid": "f8f30348-427a-4580-a00d-23ee70ee91c9",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": null,
    "cell_ids": [5170489507341926400, 5170513696597737472, 5170513834036690944, 5170513971475644416, 5170514108914597888, 5170489868119179264, 5170489936838656000, 5170489902478917632],
    "time_slot_status": "PLANNED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": 199041,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "DRAFT",
    "draft": true,
    "allowed_to_fly": false,
    "ended": false,
    "cancelled": false,
    "flow_process_instance_id": "cf3ba9ef-effe-11ef-bc5c-8e553e73081a",
    "accepted_on": null,
    "ended_on": null,
    "acceptance_requested_on": null,
    "emergency_status": null,
    "payload_weight": null,
    "operational_gross_weight": 1.282,
    "allowed_to_request_take_off": false,
    "approved": false,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  },
  {
    "id": 63091076,
    "state": 0,
    "unique_identifier": "3e664255-9108-48c0-bf53-84f6efb50950",
    "version": 9,
    "created_by": "MICHAEL.SHCHERBAN@UNIFLY.AERO",
    "created_on": "2024-09-03 15:22:37.000000",
    "modified_by": "UniflyServices",
    "modified_on": "2024-09-03 16:23:59.000000",
    "end_time": "2024-09-03 16:23:00.000000",
    "request": null,
    "start_time": "2024-09-03 15:23:00.000000",
    "email": "michael.shcherban@unifly.aero",
    "first_name": "Michael",
    "last_name": "Shcherban",
    "mobile_number": "+32486523317",
    "phone": null,
    "company_id": 63090701,
    "name": "aaaaaaaaa",
    "validation_result_id": 63091066,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E61000000100000041000000738F61373E461940B60FA562C1C84940DFE93A281D4619404B0F5742C1C849408A94966AFC45194026B4BCE1C0C84940BAE02D4FDC451940262CC441C0C84940BA112A25BD451940A2E1F763BFC84940EB2861399F451940C9AE7A4ABEC849409F6E98D582451940289902F8BCC84940138BCE3F684519404D22D26FBBC849405CF08EB94F451940F43DB0B5B9C84940DB3E507F39451940C201DFCDB7C84940E132DFC7254519403B2511BDB5C84940078BD7C314451940456C5E88B3C8494041342C9D064519404D183735B1C84940FCE2BF76FB4419407E7F56C9AEC849400B180F6CF3441940CCEAB44AACC849401265EC90EE441940D7DD78BFA9C8494017974FF1EC441940DDECE72DA7C849404C3F3891EE4419402F46579CA4C8494042E2A36CF344194046151C11A2C8494069E59777FB441940EAE57B929FC84940CC213F9E06451940012E9D269DC84940F9D21AC514451940012478D39AC84940CD6846C9254519409107C89E98C84940DD94CD80394519407100FD8D96C84940E6BE13BB4F451940A1B62EA694C8494015E14B4168451940ACC40FEC92C8494089A4FFD6824519403523E26391C84940DC70A43A9F4519401CAA6C1190C8494045FF3C26BD4519403DC1F1F78EC8494027E30550DC4519409C57271A8EC84940C15E2B6BFC451940F134307A8DC8494018C486281D461940D8B596198DC84940738F61373E461940BBFF48F98CC84940CD5A3C465F461940D8B596198DC8494025C0970380461940F134307A8DC84940BF3BBD1EA04619409C57271A8EC84940A01F8648BF4619403DC1F1F78EC8494009AE1E34DD4619401CAA6C1190C849405C7AC397F94619403523E26391C84940D03D772D14471940ACC40FEC92C849400160AFB32C471940A1B62EA694C849400A8AF5ED424719407100FD8D96C849401AB67CA5564719409107C89E98C84940EE4BA8A967471940012478D39AC8494019FD83D075471940012E9D269DC849407E392BF780471940EAE57B929FC84940A43C1F028947194046151C11A2C849409ADF8ADD8D4719402F46579CA4C84940CE87737D8F471940DDECE72DA7C84940D4B9D6DD8D471940D7DD78BFA9C84940DB06B40289471940CCEAB44AACC84940EB3B03F8804719407E7F56C9AEC84940A5EA96D1754719404D183735B1C84940DE93EBAA67471940456C5E88B3C8494006ECE3A6564719403B2511BDB5C849400BE072EF42471940C201DFCDB7C849408A2E34B52C471940F43DB0B5B9C84940D393F42E144719404D22D26FBBC8494048B02A99F9461940289902F8BCC84940FBF56135DD461940C9AE7A4ABEC849402B0D9949BF461940A2E1F763BFC849402B3E951FA0461940262CC441C0C849405C8A2C048046194026B4BCE1C0C84940073588465F4619404B0F5742C1C84940738F61373E461940B60FA562C1C84940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 11,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "M",
    "meta_data": {"originalGeometry": {"type": "Circle", "radius": 88.92681475524878, "properties": {"radius_units": "m"}, "coordinates": [6.318596711473093, 51.56760191499728]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "650e3ab8-53c0-4c6f-ab36-e953eaec4310",
    "modified_by_uid": "650e3ab8-53c0-4c6f-ab36-e953eaec4310",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": null,
    "cell_ids": [5172209435585544192, 5172209641743974400, 5172209555844628480, 5172209469945282560, 5172209659192279040],
    "time_slot_status": "ENDED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": 199041,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "WITHDRAWN",
    "draft": false,
    "allowed_to_fly": false,
    "ended": true,
    "cancelled": true,
    "flow_process_instance_id": "5d02508c-6a08-11ef-b66c-3a7df2270ee1",
    "accepted_on": "2024-09-03 15:23:39.755019",
    "ended_on": null,
    "acceptance_requested_on": "2024-09-03 15:23:14.441849",
    "emergency_status": null,
    "payload_weight": 0,
    "operational_gross_weight": 1.5,
    "allowed_to_request_take_off": false,
    "approved": false,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  },
  {
    "id": 63092121,
    "state": 0,
    "unique_identifier": "69dd8f22-7935-46e4-8326-b8bb656133f0",
    "version": 9,
    "created_by": "ARIANEDELFINOLABICHE+45@GMAIL.COM",
    "created_on": "2024-09-13 15:30:29.000000",
    "modified_by": "UniflyServices",
    "modified_on": "2024-09-13 16:30:32.000000",
    "end_time": "2024-09-13 16:30:00.000000",
    "request": null,
    "start_time": "2024-09-13 15:38:00.000000",
    "email": "arianedelfinolabiche+45@gmail.com",
    "first_name": "A",
    "last_name": "DL45",
    "mobile_number": "+32479714063",
    "phone": null,
    "company_id": 63091421,
    "name": "Test 13092024-01",
    "validation_result_id": 63092111,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E6100000010000004100000089CFE09774ED104027E440DE909C4940DE84013503ED104002659C6E909C4940DD71BAE992EC10401F33C2208F9C4940ECFEF1CA24EC1040F089E9F78C9C49406A9F31E8B9EB1040BCA565F9899C494054EE074953EB10405DA0982C869C49402C857EEAF1EA1040353AE19A819C4940CBD3A9BC96EA104068BC834F7C9C494002FF58A042EA1040912D8E57769C4940327CEB64F6E91040721DB8C16F9C494010C251C6B2E9104081573E9E689C4940A5FB3D6B78E91040A8D5BAFE609C49404E3389E347E910407256F9F5589C494029E9D0A621E91040B701C997509C49407B7C501306E910403D8ECBF8479C49402D3BF96CF5E81040F760422E3F9C4940804FCBDCEFE810405323DA4D369C494091237170F5E810400F52756D2D9C4940142E1E1A06E910403648F6A2249C49404A75B1B021E910407A4B09041C9C4940496E1BF047E91040D81EEFA5139C4940BB38067A78E91040189F489D0B9C49402794BED6B2E910407AEAE3FD039C4940884C5B76F6E9104082908BDAFC9B4940DF4220B242EA10405042D844F69B494021A419CE96EA10406475054DF09B49404457EBFAF1EA10409263C901EB9B49406A2BD05753EB1040A5CA3070E69B494066DAC3F4B9EB1040BDC47EA3E29B49400F8BD2D424EC1040A10811A5DF9B4940762388F092EC10402FD6487CDD9B4940426D793803ED1040BAC7782EDC9B494089CFE09774ED1040F3B4D7BEDB9B4940D03148F7E5ED1040BAC7782EDC9B49409B7B393F56EE10402FD6487CDD9B49400314EF5AC4EE1040A10811A5DF9B4940ABC4FD3A2FEF1040BDC47EA3E29B4940A873F1D795EF1040A5CA3070E69B4940CE47D634F7EF10409263C901EB9B4940F0FAA76152F010406475054DF09B4940325CA17DA6F010405042D844F69B49408A5266B9F2F0104082908BDAFC9B4940EB0A035936F110407AEAE3FD039C49405666BBB570F11040189F489D0B9C4940C830A63FA1F11040D81EEFA5139C4940C729107FC7F110407A4B09041C9C4940FE70A315E3F110403648F6A2249C4940817B50BFF3F110400F52756D2D9C4940924FF652F9F110405323DA4D369C4940E563C8C2F3F11040F760422E3F9C49409722711CE3F110403D8ECBF8479C4940E9B5F088C7F11040B701C997509C4940C46B384CA1F110407256F9F5589C49406CA383C470F11040A8D5BAFE609C494002DD6F6936F1104081573E9E689C4940DF22D6CAF2F01040721DB8C16F9C49400FA0688FA6F01040912D8E57769C494046CB177352F0104068BC834F7C9C4940E6194345F7EF1040353AE19A819C4940BEB0B9E695EF10405DA0982C869C4940A8FF8F472FEF1040BCA565F9899C494026A0CF64C4EE1040F089E9F78C9C4940352D074656EE10401F33C2208F9C4940341AC0FAE5ED104002659C6E909C494089CFE09774ED104027E440DE909C4940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 22,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "M",
    "meta_data": {"originalGeometry": {"type": "Circle", "radius": 307.3112948318073, "properties": {"radius_units": "m"}, "coordinates": [4.231890080543857, 51.22040731287515]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "6dafba81-a51f-4570-bc89-c41dbf4cf645",
    "modified_by_uid": "6dafba81-a51f-4570-bc89-c41dbf4cf645",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": null,
    "cell_ids": [5171129697987198976, 5171130349748486144, 5171129509008637952, 5171129783886544896, 5171129487533801472, 5171129612087853056, 5171129886965760000, 5171130368002097152],
    "time_slot_status": "ENDED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": null,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "WITHDRAWN",
    "draft": false,
    "allowed_to_fly": false,
    "ended": true,
    "cancelled": true,
    "flow_process_instance_id": "20fa51fa-71e5-11ef-8cf9-12646f5e4117",
    "accepted_on": "2024-09-13 15:33:12.151163",
    "ended_on": null,
    "acceptance_requested_on": "2024-09-13 15:32:07.821586",
    "emergency_status": null,
    "payload_weight": 0,
    "operational_gross_weight": 0.6,
    "allowed_to_request_take_off": false,
    "approved": false,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  },
  {
    "id": 172159752,
    "state": 1,
    "unique_identifier": "033e316c-d3a8-4ee1-8410-bf00a9cb86a5",
    "version": 7,
    "created_by": "OPERATORE2E@UNIFLY.AERO",
    "created_on": "2025-01-29 02:49:46.000000",
    "modified_by": "OPERATORE2E@UNIFLY.AERO",
    "modified_on": "2025-01-29 02:49:55.000000",
    "end_time": "2025-01-29 02:53:45.182000",
    "request": null,
    "start_time": "2025-01-29 02:51:45.182000",
    "email": "operatore2e@unifly.aero",
    "first_name": "operator",
    "last_name": "e2e",
    "mobile_number": "+380938085581",
    "phone": null,
    "company_id": 63093074,
    "name": "sigh wOpQHLiNw",
    "validation_result_id": 172159742,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E610000001000000050000003DD9F06EE13C134010E1BBEE9285494041A19E2B265F1340B07ED8B2D38549405E9395F0F36113406C6B4361F9834940A8A83FD2C54413404CF14305F18349403DD9F06EE13C134010E1BBEE92854940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 30,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "M",
    "meta_data": {"originalGeometry": {"type": "Polygon", "coordinates": [[[4.80945371003173, 51.04354652570521], [4.8429190459795, 51.045523029051196], [4.845657118920682, 51.03104797164892], [4.8171608783106095, 51.030792864012795], [4.80945371003173, 51.04354652570521]]]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "f8f30348-427a-4580-a00d-23ee70ee91c9",
    "modified_by_uid": "f8f30348-427a-4580-a00d-23ee70ee91c9",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": "2025-01-29 02:49:55.416172",
    "cell_ids": [5170489507341926400, 5170513696597737472, 5170513834036690944, 5170513971475644416, 5170514108914597888, 5170489868119179264, 5170489936838656000, 5170489902478917632],
    "time_slot_status": "ENDED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": 199041,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "ENDED",
    "draft": false,
    "allowed_to_fly": false,
    "ended": true,
    "cancelled": false,
    "flow_process_instance_id": "b313d929-ddeb-11ef-b475-66a6518010f0",
    "accepted_on": "2025-01-29 02:49:48.250071",
    "ended_on": "2025-01-29 02:49:55.085201",
    "acceptance_requested_on": "2025-01-29 02:49:48.244936",
    "emergency_status": null,
    "payload_weight": null,
    "operational_gross_weight": 1.282,
    "allowed_to_request_take_off": false,
    "approved": true,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  },
  {
    "id": 63095253,
    "state": 1,
    "unique_identifier": "ebb96d08-1695-4b47-83b8-77553503c790",
    "version": 7,
    "created_by": "OPERATORE2E@UNIFLY.AERO",
    "created_on": "2024-09-19 10:05:31.000000",
    "modified_by": "OPERATORE2E@UNIFLY.AERO",
    "modified_on": "2024-09-19 10:05:43.000000",
    "end_time": "2024-09-19 10:09:30.888000",
    "request": null,
    "start_time": "2024-09-19 10:07:30.888000",
    "email": "operatore2e@unifly.aero",
    "first_name": "operator",
    "last_name": "e2e",
    "mobile_number": "+380938085581",
    "phone": null,
    "company_id": 63093074,
    "name": "blah 6mOPE",
    "validation_result_id": 63095243,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E610000001000000050000003DD9F06EE13C134010E1BBEE9285494041A19E2B265F1340B07ED8B2D38549405E9395F0F36113406C6B4361F9834940A8A83FD2C54413404CF14305F18349403DD9F06EE13C134010E1BBEE92854940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 30,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "M",
    "meta_data": {"originalGeometry": {"type": "Polygon", "coordinates": [[[4.80945371003173, 51.04354652570521], [4.8429190459795, 51.045523029051196], [4.845657118920682, 51.03104797164892], [4.8171608783106095, 51.030792864012795], [4.80945371003173, 51.04354652570521]]]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "f8f30348-427a-4580-a00d-23ee70ee91c9",
    "modified_by_uid": "f8f30348-427a-4580-a00d-23ee70ee91c9",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": "2024-09-19 10:05:43.368136",
    "cell_ids": [5170489507341926400, 5170513696597737472, 5170513834036690944, 5170513971475644416, 5170514108914597888, 5170489868119179264, 5170489936838656000, 5170489902478917632],
    "time_slot_status": "ENDED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": 199041,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "ENDED",
    "draft": false,
    "allowed_to_fly": false,
    "ended": true,
    "cancelled": false,
    "flow_process_instance_id": "b49fb404-766e-11ef-81fc-aad67f9b004d",
    "accepted_on": "2024-09-19 10:05:33.041102",
    "ended_on": "2024-09-19 10:05:43.005732",
    "acceptance_requested_on": "2024-09-19 10:05:33.034268",
    "emergency_status": null,
    "payload_weight": null,
    "operational_gross_weight": 1.282,
    "allowed_to_request_take_off": false,
    "approved": true,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  },
  {
    "id": 19239343,
    "state": 0,
    "unique_identifier": "0e662417-0ca6-4d31-a466-037538841c74",
    "version": 7,
    "created_by": "JOHNDOE@GMAIL.COM",
    "created_on": "2024-08-26 08:25:52.000000",
    "modified_by": null,
    "modified_on": "2024-08-27 00:00:00.000000",
    "end_time": "2024-08-26 09:26:00.000000",
    "request": null,
    "start_time": "2024-08-26 08:26:00.000000",
    "email": null,
    "first_name": "Jane",
    "last_name": "Doe",
    "mobile_number": null,
    "phone": null,
    "company_id": 19239245,
    "name": "Delete 1",
    "validation_result_id": 19239333,
    "legacy_status": null,
    "type": 0,
    "operation_geo": null,
    "safetyzone_geo": null,
    "additional_information": "",
    "geom": "0103000020E61000000100000041000000F2EF99913D3C1840B95A9B4FA8FB4940BF2C59DD143C1840632F2E28A8FB49407560748DEC3B1840DDE247B2A7FB494020045005C53B1840FE250BEFA6FB4940DDF763A69E3B1840105859E0A5FB49407F274BCF793B1840B8E3CD88A4FB49400840DADA563B184022D1B7EBA2FB494095B53F1F363B18402A9D110DA1FB49406A422FED173B1840E36977F19EFB494045EB1A8FFC3A184060A01B9E9CFB4940B6737B48E43A18401A20BA189AFB494026072A55CF3A18405E1B8A6797FB49407FB0CCE8BD3A1840C0C32E9194FB4940040C572EB03A184047ECA69C91FB4940036DA047A63A1840D4C93B918EFB4940C77B104DA03A184036FC6E768BFB49400B19634D9E3A1840440CE85388FB4940701A844DA03A1840958C613185FB4940E0388348A63A18406F0B961682FB4940E24DA02FB03A1840E2042D0B7FFB494023C16FEABD3A1840FE03A8167CFB4940D8CB1657CF3A1840BA21504079FB4940A2FC9E4AE43A1840160F248F76FB4940CD2D6091FC3A1840D1D6C60974FB49402AE87FEF173B18401D816FB671FB49401DF88421363B1840A5C1D99A6FFB4940F3C8FDDC563B1840B0D537BC6DFB494031EC37D1793B18402FB5251F6CFB4940820807A89E3B184031B69DC76AFB4940FD459906C53B1840D9BEEEB869FB4940542C578EEC3B1840E21DB4F568FB49406ACBCCDD143C1840D51DCF7F68FB4940F2EF99913D3C1840C062625868FB49407B146745663C1840D51DCF7F68FB494090B3DC948E3C1840E21DB4F568FB4940E8999A1CB63C1840D9BEEEB869FB494062D72C7BDC3C184031B69DC76AFB4940B4F3FB51013D18402FB5251F6CFB4940F0163646243D1840B0D537BC6DFB4940C7E7AE01453D1840A5C1D99A6FFB4940BBF7B333633D18401D816FB671FB494018B2D3917E3D1840D1D6C60974FB494042E394D8963D1840160F248F76FB49400C141DCCAB3D1840BA21504079FB4940C11EC438BD3D1840FE03A8167CFB4940039293F3CA3D1840E2042D0B7FFB494005A7B0DAD43D18406F0B961682FB494074C5AFD5DA3D1840958C613185FB4940D9C6D0D5DC3D1840440CE85388FB49401D6423D6DA3D184036FC6E768BFB4940E17293DBD43D1840D4C93B918EFB4940E0D3DCF4CA3D184047ECA69C91FB4940662F673ABD3D1840C0C32E9194FB4940BDD809CEAB3D18405E1B8A6797FB49402F6CB8DA963D18401A20BA189AFB49409FF418947E3D184060A01B9E9CFB49407A9D0436633D1840E36977F19EFB49404F2AF403453D18402A9D110DA1FB4940DC9F5948243D184022D1B7EBA2FB494066B8E853013D1840B8E3CD88A4FB494008E8CF7CDC3C1840105859E0A5FB4940C4DBE31DB63C1840FE250BEFA6FB49406E7FBF958E3C1840DDE247B2A7FB494025B3DA45663C1840632F2E28A8FB4940F2EF99913D3C1840B95A9B4FA8FB4940",
    "lower_limit_altitude": 0,
    "lower_limit_reference": "GND",
    "lower_limit_unit": "M",
    "upper_limit_altitude": 100,
    "upper_limit_reference": "GND",
    "upper_limit_unit": "M",
    "meta_data": {"originalGeometry": {"type": "Circle", "radius": 108.53077074870323, "properties": {"radius_units": "m"}, "coordinates": [6.058828616161906, 51.96509790367915]}},
    "url": null,
    "takeoff_latitude": null,
    "takeoff_longitude": null,
    "land_latitude": null,
    "land_longitude": null,
    "created_by_uid": "e6194780-7368-462f-9586-c4ccd34e5254",
    "modified_by_uid": "e6194780-7368-462f-9586-c4ccd34e5254",
    "activity_id": 116291,
    "notification_status": "NO_NOTIFICATIONS",
    "ruleset_code": "DEMO",
    "security_group_id": null,
    "external_reference": null,
    "archived_on": null,
    "cell_ids": [5172270540085264384, 5172281320453177344, 5172281311863242752, 5172270514315460608, 5172280886661480448, 5172270509752057856, 5172281281798471680, 5172270548675198976],
    "time_slot_status": "ENDED",
    "mobile_verification_uuid": null,
    "mobile_verified": null,
    "markers": [],
    "priority_group_id": null,
    "pinned": false,
    "deviation_threshold_in_meter_horizontal": 0,
    "deviation_threshold_in_meter_vertical": 0,
    "line_of_sight": "VLOS",
    "recurring_operation_id": null,
    "status": "WITHDRAWN",
    "draft": false,
    "allowed_to_fly": false,
    "ended": true,
    "cancelled": true,
    "flow_process_instance_id": "ce78a2e1-6384-11ef-bef6-02421b3a60f0",
    "accepted_on": "2024-08-26 08:26:02.920568",
    "ended_on": null,
    "acceptance_requested_on": "2024-08-26 08:26:02.912611",
    "emergency_status": null,
    "payload_weight": 0,
    "operational_gross_weight": 1.15,
    "allowed_to_request_take_off": false,
    "approved": false,
    "deviation_threshold_temporal_before": null,
    "deviation_threshold_temporal_after": null
  }
]
```

Navigate to the assistant and enter something like:
```
summarize operation with name carpool VJudc
```

This will yield something like:
```
Assistant
**Operation Summary: Carpool VJudc**

- **Operator Details**: The operation was modified by "OPERATORE2E@UNIFLY.AERO," with the modification timestamp being February 21, 2025, at 02:51:55. The operator's full name is "operator e2e," and their contact email is "operatore2e@unifly.aero." They can be reached via mobile number +380938085581.

- **Operation Timing**: 
  - Start Time: February 21, 2025, at 02:53:53
  - End Time: February 21, 2025, at 02:55:53

  The operation lasted approximately 2 minutes and 0.3 seconds.

- **Company Information**: This operation was conducted under the company ID 63093074.

- **Operation Details**:
  - Name: Carpool VJudc
  - Type: The type is indicated by "0," which typically refers to a specific category of operations within the system.
  - Validation Result ID: 222084706

- **Geographical and Safety Information**: There are no specified geographical or safety zone details for this operation.

- **Additional Notes**: No additional information was provided regarding this operation.

This summary provides an overview of the key aspects of the "Carpool VJudc" operation, focusing on operator details, timing, company affiliation, and operational specifics.
```

If you go to Extract data you can generate structured data as output:
```
carpool VJudc 
```

Yields something like this. At this time the data matching is not working properly and the LLM hallucinates responses quite often

```
{
"uniqueIdentifier": "UAS12345",
"name": "Drone Delivery Operation",
"createdOn": "2023-10-01T12:00:00Z",
"validationStatus": "Validated",
"status": "Completed",
"startTime": "2023-10-01T14:30:00Z",
"endTime": "2023-10-01T15:45:00Z",
"duration": "01/15/00",
"upperLimitAltitude": 120,
"upperLimitUnit": "meters",
"timeslotStatus": "Confirmed",
"approved": true
}
```