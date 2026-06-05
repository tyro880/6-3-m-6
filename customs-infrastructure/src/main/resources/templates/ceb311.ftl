<?xml version="1.0" encoding="UTF-8"?>
<ceb:CEB311Message xmlns:ceb="http://www.chinaport.gov.cn/ceb"
                    xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                    guid="${message.guid}" version="${message.version}">
    <ceb:Order>
        <ceb:OrderHead>
            <ceb:guid>${head.guid}</ceb:guid>
            <ceb:appType>${head.appType}</ceb:appType>
            <ceb:appTime>${head.appTime}</ceb:appTime>
            <ceb:appStatus>${head.appStatus}</ceb:appStatus>
            <ceb:orderNo>${head.orderNo}</ceb:orderNo>
            <ceb:ebpCode>${head.ebpCode!''}</ceb:ebpCode>
            <ceb:ebpName>${head.ebpName!''}</ceb:ebpName>
            <ceb:ebcCode>${head.ebcCode!''}</ceb:ebcCode>
            <ceb:ebcName>${head.ebcName!''}</ceb:ebcName>
            <ceb:customsCode>${head.customsCode!''}</ceb:customsCode>
            <ceb:portCode>${head.portCode!''}</ceb:portCode>
            <ceb:ieFlag>${head.ieFlag!'I'}</ceb:ieFlag>
            <ceb:totalValue>${head.totalValue!0}</ceb:totalValue>
            <ceb:currency>${head.currency!'142'}</ceb:currency>
            <ceb:totalWeight>${head.totalWeight!0}</ceb:totalWeight>
            <ceb:totalPackages>${head.totalPackages!0}</ceb:totalPackages>
        </ceb:OrderHead>
<#list goods as item>
        <ceb:OrderList>
            <ceb:gnum>${item.gnum}</ceb:gnum>
            <ceb:itemNo>${item.itemNo!''}</ceb:itemNo>
            <ceb:itemName>${item.itemName}</ceb:itemName>
            <ceb:gmodel>${item.gmodel!''}</ceb:gmodel>
            <ceb:itemDescribe>${item.itemDescribe!''}</ceb:itemDescribe>
            <ceb:hscode>${item.hscode}</ceb:hscode>
            <ceb:barCode>${item.barCode!''}</ceb:barCode>
            <ceb:unit>${item.unit}</ceb:unit>
            <ceb:qty>${item.qty}</ceb:qty>
            <ceb:price>${item.price}</ceb:price>
            <ceb:totalPrice>${item.totalPrice}</ceb:totalPrice>
            <ceb:currency>${item.currency!'142'}</ceb:currency>
            <ceb:country>${item.country!''}</ceb:country>
        </ceb:OrderList>
</#list>
    </ceb:Order>
    <ceb:BaseTransfer>
        <ceb:copCode>${transfer.copCode!''}</ceb:copCode>
        <ceb:copName>${transfer.copName!''}</ceb:copName>
        <ceb:dxpMode>DXP</ceb:dxpMode>
        <ceb:dxpId>${transfer.dxpId!''}</ceb:dxpId>
    </ceb:BaseTransfer>
</ceb:CEB311Message>
