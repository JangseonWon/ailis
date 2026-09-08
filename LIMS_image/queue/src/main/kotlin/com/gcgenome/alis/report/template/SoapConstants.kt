package com.gcgenome.alis.report.template

class SoapConstants {
    companion object {
        val API_GET_PATIENT_TEST_WORKLIST_TEMPLATE = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<soap12:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap12=\"http://www.w3.org/2003/05/soap-envelope\">" +
                "  <soap12:Header>" +
                "    <AuthenticationHeader xmlns=\"http://tempuri.org/\">" +
                "      <UserName>{:username}</UserName>" +
                "      <Password>{:password}</Password>" +
                "    </AuthenticationHeader>" +
                "  </soap12:Header>" +
                "  <soap12:Body>" +
                "    <GetPatientTestWorkList xmlns=\"http://tempuri.org/\">" +
                "      <req>" +
                "        <StatustIndex>{:status}</StatustIndex>" +
                "        <WorkCode>{:workcode}</WorkCode>" +
                "        <BeginDate>{:date-from}</BeginDate>" +
                "        <EndDate>{:date-to}</EndDate>" +
                "      </req>" +
                "    </GetPatientTestWorkList>" +
                "  </soap12:Body>" +
                "</soap12:Envelope>"
        val API_SET_UPLOAD_LAB_REGFILE_TEMPLATE = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<soap12:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap12=\"http://www.w3.org/2003/05/soap-envelope\">" +
                "<soap12:Header>" +
                "<AuthenticationHeader xmlns=\"http://tempuri.org/\">" +
                "<UserName>{:username}</UserName>" +
                "<Password>{:password}</Password>" +
                "</AuthenticationHeader>" +
                "</soap12:Header>" +
                "<soap12:Body>" +
                "<SetUploadLabRegFile xmlns=\"http://tempuri.org/\">" +
                "<req>" +
                "<LabRegDate>{:date}</LabRegDate>" +
                "<LabRegNo>{:reqno}</LabRegNo>" +
                "<ReportCode>{:code}</ReportCode>" +
                "<TestCode>{:code}</TestCode>" +
                "<FileDisplayName>{:file-name}</FileDisplayName>" +
                "<FileExt>{:file-ext}</FileExt>" +
                "<FileSize>{:file-size}</FileSize>" +
                "<FileKind>{:file-type}</FileKind>" +
                "<FileBuffer>{:file-data}</FileBuffer>" +
                "<FileCreateTime>{:file-date}</FileCreateTime>" +
                "<FileDescription>{:file-desc}</FileDescription>" +
                "<TextReport>{:text-report}</TextReport>" +
                "<MemberID>{:member-id}</MemberID>" +
                "</req>" +
                "</SetUploadLabRegFile>" +
                "</soap12:Body>" +
                "</soap12:Envelope>"
        val API_SET_REPORT_PUBLISH_END = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<soap12:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap12=\"http://www.w3.org/2003/05/soap-envelope\">" +
                "<soap12:Header>" +
                "<AuthenticationHeader xmlns=\"http://tempuri.org/\">" +
                "<UserName>{:username}</UserName>" +
                "<Password>{:password}</Password>" +
                "</AuthenticationHeader>" +
                "</soap12:Header>" +
                "<soap12:Body>" +
                "<ReportPublishEnd xmlns=\"http://tempuri.org/\">" +
                "<labRegDate>{:date}</labRegDate>" +
                "<labRegNo>{:reqno}</labRegNo>" +
                "<reportCode>{:code}</reportCode>" +
                "<errorMsg></errorMsg>" +
                "</ReportPublishEnd>" +
                "</soap12:Body>" +
                "</soap12:Envelope>"
        val API_SET_REPORT_PUBLISH_CANCEL = "<?xml version=\"1.0\" encoding=\"utf-8\"?>" +
                "<soap12:Envelope xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:xsd=\"http://www.w3.org/2001/XMLSchema\" xmlns:soap12=\"http://www.w3.org/2003/05/soap-envelope\">" +
                "<soap12:Header>" +
                "<AuthenticationHeader xmlns=\"http://tempuri.org/\">" +
                "<UserName>{:username}</UserName>" +
                "<Password>{:password}</Password>" +
                "</AuthenticationHeader>" +
                "</soap12:Header>" +
                "<soap12:Body>" +
                "<ReportPublishCancel xmlns=\"http://tempuri.org/\">" +
                "<labRegDate>{:date}</labRegDate>" +
                "<labRegNo>{:reqno}</labRegNo>" +
                "<reportCode>{:code}</reportCode>" +
                "<errorMsg></errorMsg>" +
                "</ReportPublishCancel>" +
                "</soap12:Body>" +
                "</soap12:Envelope>"
        val API_GET_GENE_DATA_TEMPLATE = """<?xml version="1.0" encoding="utf-8"?>
<soap12:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap12="http://www.w3.org/2003/05/soap-envelope">
  <soap12:Header>
<AuthenticationHeader xmlns="http://tempuri.org/"><UserName>{:username}</UserName><Password>{:password}</Password></AuthenticationHeader>  </soap12:Header>
  <soap12:Body>
    <GetListGeneDataTemplateItem xmlns="http://tempuri.org/">
      <GeneDataTemplateID>{:templateid}</GeneDataTemplateID>
      <errorMsg></errorMsg>
    </GetListGeneDataTemplateItem>
  </soap12:Body>
</soap12:Envelope>"""
        val API_GET_LIST_GENE_DATA_RESULT = """<?xml version="1.0" encoding="utf-8"?>
<soap12:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap12="http://www.w3.org/2003/05/soap-envelope">
  <soap12:Header>
<AuthenticationHeader xmlns="http://tempuri.org/"><UserName>{:username}</UserName><Password>{:password}</Password></AuthenticationHeader>  </soap12:Header>
  <soap12:Body>
    <GetListGeneDataResult xmlns="http://tempuri.org/">
      <regDate>{:date}</regDate>
      <regNo>{:reqno}</regNo>
      <testCode>{:code}</testCode>
      <errorMsg></errorMsg>
    </GetListGeneDataResult>
  </soap12:Body>
</soap12:Envelope>"""
        val API_DELETE_GENE_DATA_RESULT = """<?xml version="1.0" encoding="utf-8"?>
<soap12:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap12="http://www.w3.org/2003/05/soap-envelope">
  <soap12:Header>
<AuthenticationHeader xmlns="http://tempuri.org/"><UserName>{:username}</UserName><Password>{:password}</Password></AuthenticationHeader>  </soap12:Header>
  <soap12:Body>
    <DeleteGeneDataResult xmlns="http://tempuri.org/">
      <LabRegDate>{:date}</LabRegDate>
      <LabRegNo>{:reqno}</LabRegNo>
      <OrderCode>{:code}</OrderCode>
      <GeneDataRowSeq>{:row}</GeneDataRowSeq>
      <errorMsg></errorMsg>
    </DeleteGeneDataResult>
  </soap12:Body>
</soap12:Envelope>"""
        val API_SAVE_GENE_DATA_RESULT = """<?xml version="1.0" encoding="utf-8"?>
<soap12:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap12="http://www.w3.org/2003/05/soap-envelope">
  <soap12:Header>
<AuthenticationHeader xmlns="http://tempuri.org/"><UserName>{:username}</UserName><Password>{:password}</Password></AuthenticationHeader>  </soap12:Header>
  <soap12:Body>
    <SaveGeneDataResult xmlns="http://tempuri.org/">
      <LabRegDate>{:date}</LabRegDate>
      <LabRegNo>{:reqno}</LabRegNo>
      <OrderCode>{:code}</OrderCode>
      <GeneDataRowSeq>{:row}</GeneDataRowSeq>
      <GeneDataID>{:key}</GeneDataID>
      <GeneDataResult01>{:value}</GeneDataResult01>
      <errorMsg></errorMsg>
    </SaveGeneDataResult>
  </soap12:Body>
</soap12:Envelope>"""
        val API_GET_LIST_GENERAL_FILE = """<?xml version="1.0" encoding="utf-8"?>
<soap12:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap12="http://www.w3.org/2003/05/soap-envelope">
  <soap12:Header>
    <AuthenticationHeader xmlns="http://tempuri.org/">
      <UserName>{:username}</UserName>
      <Password>{:password}</Password>
    </AuthenticationHeader>
  </soap12:Header>
  <soap12:Body>
    <GetListLabRegFile xmlns="http://tempuri.org/">
      <LabRegDate>{:date}</LabRegDate>
      <LabRegNo>{:reqno}</LabRegNo>
      <ReportCode>{:code}</ReportCode>
      <TestCode>{:code}</TestCode>
      <errorMsg></errorMsg>
    </GetListLabRegFile>
  </soap12:Body>
</soap12:Envelope>"""
        val API_DELETE_LIST_GENERAL_FILE = """<?xml version="1.0" encoding="utf-8"?>
<soap12:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap12="http://www.w3.org/2003/05/soap-envelope">
  <soap12:Header>
    <AuthenticationHeader xmlns="http://tempuri.org/">
      <UserName>{:username}</UserName>
      <Password>{:password}</Password>
    </AuthenticationHeader>
  </soap12:Header>
  <soap12:Body>
    <DeleteLabRegFile xmlns="http://tempuri.org/">
      <LabRegFileID>{:fileId}</LabRegFileID>
      <errorMsg></errorMsg>
    </DeleteLabRegFile>
  </soap12:Body>
</soap12:Envelope>"""
        val API_SET_LAB_REG_URL = """<?xml version="1.0" encoding="utf-8"?>
<soap12:Envelope xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap12="http://www.w3.org/2003/05/soap-envelope">
  <soap12:Header>
    <AuthenticationHeader xmlns="http://tempuri.org/">
      <UserName>{:username}</UserName>
      <Password>{:password}</Password>
    </AuthenticationHeader>
  </soap12:Header>
  <soap12:Body>
    <SetLabRegUrl xmlns="http://tempuri.org/">
      <req>
        <LabRegDate>{:date}</LabRegDate>
        <LabRegNo>{:reqno}</LabRegNo>
        <ReportCode>{:code}</ReportCode>
        <TestCode>{:code}</TestCode>
        <UrlDisplayName>{:file-name}</UrlDisplayName>
        <UrlPath><![CDATA[{:url}]]></UrlPath>
        <LimsReqNo>{:reqno2}</LimsReqNo>
        <LimsItemCd>{:code2}</LimsItemCd>
        <LimsSeqno>{:seq}</LimsSeqno>
        <LimsGubun>{:ext}</LimsGubun>
        <LimsFilename>{:file-name}</LimsFilename>
        <LimsFilepath><![CDATA[{:url}]]></LimsFilepath>
        <LimsEmpno>{:member-id}</LimsEmpno>
      </req>
      <errorMsg></errorMsg>
    </SetLabRegUrl>
  </soap12:Body>
</soap12:Envelope>"""
    }
}
