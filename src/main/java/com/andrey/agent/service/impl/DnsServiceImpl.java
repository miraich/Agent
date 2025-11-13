package com.andrey.agent.service.impl;

import com.andrey.agent.dto.DnsResult;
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

import java.util.ArrayList;
import java.util.List;

@Service
public class DnsServiceImpl {

    public DnsResult dnsLookup(String host) throws TextParseException {
        DnsResult dnsResult = new DnsResult(
                getARecords(host),
                getAAAARecords(host),
                getMXRecords(host),
                getNSRecords(host),
                getTXTRecords(host)
        );
        if (dnsResult.A() == null && dnsResult.AAAA() == null && dnsResult.MX() == null
                && dnsResult.NS() == null && dnsResult.TXT() == null) {
            throw new TextParseException(String.format("No DNS records found for host %s", host));
        }
        return dnsResult;
    }

    private List<String> getARecords(String host) throws TextParseException {
        List<String> records = new ArrayList<>();
        Lookup lookup = new Lookup(host, Type.A);
        Record[] dnsRecords = lookup.run();

        if (dnsRecords != null) {
            for (Record record : dnsRecords) {
                if (record instanceof ARecord rec) {
                    records.add(rec.getAddress().getHostAddress());
                }
            }
            return records;
        }
        return null;
    }

    private List<String> getAAAARecords(String host) throws TextParseException {
        List<String> records = new ArrayList<>();
        Lookup lookup = new Lookup(host, Type.AAAA);
        Record[] dnsRecords = lookup.run();

        if (dnsRecords != null) {
            for (Record record : dnsRecords) {
                if (record instanceof AAAARecord rec) {
                    records.add(rec.getAddress().getHostAddress());
                }
            }
            return records;
        }
        return null;
    }

    private List<String> getMXRecords(String host) throws TextParseException {
        List<String> records = new ArrayList<>();
        Lookup lookup = new Lookup(host, Type.MX);
        Record[] dnsRecords = lookup.run();

        if (dnsRecords != null) {
            for (Record record : dnsRecords) {
                if (record instanceof MXRecord rec) {
                    records.add(rec.getTarget().toString());
                }
            }
            return records;
        }
        return null;
    }

    private List<String> getNSRecords(String host) throws TextParseException {
        List<String> records = new ArrayList<>();
        Lookup lookup = new Lookup(host, Type.NS);
        Record[] dnsRecords = lookup.run();

        if (dnsRecords != null) {
            for (Record record : dnsRecords) {
                if (record instanceof NSRecord rec) {
                    records.add(rec.getTarget().toString());
                }
            }
            return records;
        }
        return null;
    }

    private List<String> getTXTRecords(String host) throws TextParseException {
        List<String> records = new ArrayList<>();
        Lookup lookup = new Lookup(host, Type.TXT);
        Record[] dnsRecords = lookup.run();

        if (dnsRecords != null) {
            for (Record record : dnsRecords) {
                if (record instanceof TXTRecord rec) {
                    records.addAll(rec.getStrings());
                }
            }
            return records;
        }
        return null;
    }
}
