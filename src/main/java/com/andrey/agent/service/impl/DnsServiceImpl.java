package com.andrey.agent.service.impl;

import org.springframework.stereotype.Service;
import org.xbill.DNS.AAAARecord;
import org.xbill.DNS.ARecord;
import org.xbill.DNS.Lookup;
import org.xbill.DNS.MXRecord;
import org.xbill.DNS.NSRecord;
import org.xbill.DNS.Record;
import org.xbill.DNS.TXTRecord;
import org.xbill.DNS.TextParseException;
import org.xbill.DNS.Type;

@Service
public class DnsServiceImpl {

    public void dnsLookup(String host) {
        try {
            Lookup lookup = new Lookup(host, Type.TXT);
            Record[] records = lookup.run();

            for (Record record : records) {
                switch (record.getType()) {
                    case Type.A -> System.out.println("A: " + ((ARecord) record).getAddress().getHostAddress());
                    case Type.AAAA ->
                            System.out.println("AAAA: " + ((AAAARecord) record).getAddress().getHostAddress());
                    case Type.MX ->
                            System.out.println("MX: " + ((MXRecord) record).getTarget() + " (priority: " + ((MXRecord) record).getPriority() + ")");
                    case Type.NS -> System.out.println("NS: " + ((NSRecord) record).getTarget());
                    case Type.TXT -> System.out.println("TXT: " + String.join("", ((TXTRecord) record).getStrings()));
                }
            }
        } catch (TextParseException e) {
            e.printStackTrace();
        }
    }
}
