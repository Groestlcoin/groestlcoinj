/*
 * Copyright by the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.bitcoinj.test.support;

import org.bitcoinj.base.BitcoinNetwork;

import static org.bitcoinj.base.BitcoinNetwork.MAINNET;
import static org.bitcoinj.base.BitcoinNetwork.TESTNET;
import static org.bitcoinj.base.BitcoinNetwork.REGTEST;

/**
 * AddressData wrapper class with valid and invalid address test vectors.
 */
public class AddressData {
    public static AddressData[] VALID_ADDRESSES = {
            // from BIP350 (includes the corrected BIP173 vectors):
            new AddressData("GRS1QW508D6QEJXTDG4Y5R3ZARVARY0C5XW7K3K4SJ5", MAINNET,
                    "0014751e76e8199196d454941c45d1b3a323f1433bd6", 0),
            new AddressData("tgrs1qrp33g0q5c5txsp9arysrx4k6zdkfs4nce4xj0gdcccefvpysxf3quvjfuq", TESTNET,
                    "00201863143c14c5166804bd19203356da136c985678cd4d27a1b8c6329604903262", 0),
            new AddressData("GRS1SW50QUA74JP", MAINNET, "6002751e", 16),
            new AddressData("grs1zw508d6qejxtdg4y5r3zarvaryv8vlr2l", MAINNET, "5210751e76e8199196d454941c45d1b3a323", 2),
            new AddressData("tgrs1qqqqqp399et2xygdj5xreqhjjvcmzhxw4aywxecjdzew6hylgvsess668a6", TESTNET,
                    "0020000000c4a5cad46221b2a187905e5266362b99d5e91c6ce24d165dab93e86433", 0),
            new AddressData("tgrs1pqqqqp399et2xygdj5xreqhjjvcmzhxw4aywxecjdzew6hylgvses6d6w9x", TESTNET,
                    "5120000000c4a5cad46221b2a187905e5266362b99d5e91c6ce24d165dab93e86433", 1),
            new AddressData("grs1p0xlxvlhemja6c4dqv22uapctqupfhlxm9h8z3k2e72q4k9hcz7vqddt7at", MAINNET,
                    "512079be667ef9dcbbac55a06295ce870b07029bfcdb2dce28d959f2815b16f81798", 1),
            // P2A (pay-to-anchor) output script address representations
            new AddressData("grs1pfeesynp3w6", MAINNET, "51024e73", 1),
            new AddressData("tgrs1pfeessvccnu", TESTNET, "51024e73", 1),
            new AddressData("grsrt1pfees4ylud6", REGTEST, "51024e73", 1),
    };
    public static String[] INVALID_ADDRESSES = {
            // from BIP173:
            "tc1qw508d6qejxtdg4y5r3zarvary0c5xw7kg3g4ty", // Invalid human-readable part
            "grs1qw508d6qejxtdg4y5r3zarvary0c5xw7kv8f3t5", // Invalid checksum
            "GRS13W508D6QEJXTDG4Y5R3ZARVARY0C5XW7KWYN0ST", // Invalid witness version
            "grs1rw5v4pps9", // Invalid program length
            "grs10w508d6qejxtdg4y5r3zarvary0c5xw7kw508d6qejxtdg4y5r3zarvary0c5xw7kw5m5pmg5", // Invalid program length
            "GRS1QR508D6QEJXTDG4Y5R3ZARVARYVLD3SHW", // Invalid program length for witness version 0 (per BIP141)
            "tgrs1qrp33g0q5c5txsp9arysrx4k6zdkfs4nce4xj0gdcccefvpysxf3pp6XuPj", // Mixed case
            "grs1zw508d6qejxtdg4y5r3zarvaryvqktx56l", // Zero padding of more than 4 bits
            "tgrs1qrp33g0q5c5txsp9arysrx4k6zdkfs4nce4xj0gdcccefvpysxf3pp6xupj", // Non-zero padding in 8-to-5 conversion
            "grs1u6eyss", // Empty data section

            // from BIP350:
            "tc1qw508d6qejxtdg4y5r3zarvary0c5xw7kg3g4ty", // Invalid human-readable part
            "grs1qw508d6qejxtdg4y5r3zarvary0c5xw7kv8f3t5", // Invalid checksum
            "GRS13W508D6QEJXTDG4Y5R3ZARVARY0C5XW7KWYN0ST", // Invalid witness version
            "grs1rw5v4pps9", // Invalid program length
            "grs10w508d6qejxtdg4y5r3zarvary0c5xw7kw508d6qejxtdg4y5r3zarvary0c5xw7kw5m5pmg5", // Invalid program length
            "GRS1QR508D6QEJXTDG4Y5R3ZARVARYVLD3SHW", // Invalid program length for witness version 0 (per BIP141)
            "tgrs1qrp33g0q5c5txsp9arysrx4k6zdkfs4nce4xj0gdcccefvpysxf3pp6XuPj", // Mixed case
            "grs1zw508d6qejxtdg4y5r3zarvaryvqktx56l", // zero padding of more than 4 bits
            "tgrs1qrp33g0q5c5txsp9arysrx4k6zdkfs4nce4xj0gdcccefvpysxf3pp6xupj", // Non-zero padding in 8-to-5 conversion
            "grs1u6eyss", // Empty data section
    };
    public final String address;
    public final BitcoinNetwork expectedNetwork;
    public final String expectedScriptPubKey;
    public final int expectedWitnessVersion;

    public AddressData(String address, BitcoinNetwork expectedNetwork, String expectedScriptPubKey,
                       int expectedWitnessVersion) {
        this.address = address;
        this.expectedNetwork = expectedNetwork;
        this.expectedScriptPubKey = expectedScriptPubKey;
        this.expectedWitnessVersion = expectedWitnessVersion;
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder(this.getClass().getSimpleName()).append('{');
        s.append("address=").append(address).append(',');
        s.append("expected=").append(expectedNetwork.id()).append(',').append(expectedScriptPubKey).append(',').append(expectedWitnessVersion);
        return s.append('}').toString();
    }
}
