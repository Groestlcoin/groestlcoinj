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

package org.bitcoinj.params;

import org.bitcoinj.base.BitcoinNetwork;
import org.bitcoinj.base.internal.ByteUtils;
import org.bitcoinj.core.Block;
import org.bitcoinj.core.StoredBlock;
import org.bitcoinj.core.VerificationException;
import org.bitcoinj.base.Sha256Hash;
import org.bitcoinj.store.BlockStore;
import org.bitcoinj.store.BlockStoreException;

import java.math.BigInteger;
import java.time.Instant;

import static org.bitcoinj.base.internal.Preconditions.checkState;

/**
 * <p>Parameters for the Groestlcoin signet, a separate public instance of Groestlcoin that has relaxed rules
 * suitable for development and testing of applications and new Groestlcoin versions.</p>
 * <p>See <a href="https://github.com/bitcoin/bips/blob/master/bip-0325.mediawiki">BIP325</a>
 */
public class SigNetParams extends BitcoinNetworkParams {
    public static final int TESTNET_MAJORITY_WINDOW = 100;
    public static final int TESTNET_MAJORITY_REJECT_BLOCK_OUTDATED = 75;
    public static final int TESTNET_MAJORITY_ENFORCE_BLOCK_UPGRADE = 51;
    private static final long GENESIS_DIFFICULTY = 0x1e00ffff;
    private static final Instant GENESIS_TIME = Instant.ofEpochSecond(1606082400);
    private static final long GENESIS_NONCE = 14675970;
    private static final Sha256Hash GENESIS_HASH = Sha256Hash.wrap("0000007fcaa2a27993c6cde9e7818c254357af517b876ceba2f23592bb14ab31");

    public SigNetParams() {
        super(BitcoinNetwork.SIGNET);

        targetTimespan = TARGET_TIMESPAN;
        maxTarget = new BigInteger(ByteUtils.parseHex("00000377ae000000000000000000000000000000000000000000000000000000"));

        port = 31331;
        packetMagic = 0x6f892b8f;
        dumpedPrivateKeyHeader = 239;
        addressHeader = 0x6f;
        p2shHeader = 196;
        segwitAddressHrp = "tgrs";
        spendableCoinbaseDepth = 100;
        bip32HeaderP2PKHpub = 0x043587cf; // The 4 byte header that serializes in base58 to "tpub".
        bip32HeaderP2PKHpriv = 0x04358394; // The 4 byte header that serializes in base58 to "tprv"
        bip32HeaderP2WPKHpub = bip32HeaderP2PKHpub;
        bip32HeaderP2WPKHpriv = bip32HeaderP2PKHpriv;

        majorityEnforceBlockUpgrade = TESTNET_MAJORITY_ENFORCE_BLOCK_UPGRADE;
        majorityRejectBlockOutdated = TESTNET_MAJORITY_REJECT_BLOCK_OUTDATED;
        majorityWindow = TESTNET_MAJORITY_WINDOW;

        dnsSeeds = new String[] {
                "95.179.191.212",
                "fe80::5400:1ff:feed:a3cc",
                "198.199.105.43",
                "2604:a880:1:20::96:6001",
        };
        addrSeeds = new int[] {
                0x5FB3BFD4, // 95.179.191.212
                0xC6C7692B, // 198.199.105.43
        };
    }

    private static SigNetParams instance;
    public static synchronized SigNetParams get() {
        if (instance == null) {
            instance = new SigNetParams();
        }
        return instance;
    }

    @Override
    public void checkDifficultyTransitions(final StoredBlock storedPrev, final Block nextBlock,
                                           final BlockStore blockStore)
            throws VerificationException, BlockStoreException {
        // Groestlcoin Core does not enforce GetNextWorkRequired() before height 100000
        // (see validation.cpp). The public Groestlcoin signet uses the maximum target for those blocks.
        if (storedPrev.getHeight() < (100000 - 1)
                && nextBlock.getDifficultyTarget() == ByteUtils.encodeCompactBits(maxTarget)) {
            return;
        }
        super.checkDifficultyTransitions(storedPrev, nextBlock, blockStore);
    }

    @Override
    public Block getGenesisBlock() {
        synchronized (GENESIS_HASH) {
            if (genesisBlock == null) {
                genesisBlock = Block.createGenesis(GENESIS_TIME, GENESIS_DIFFICULTY, GENESIS_NONCE);
                genesisBlock.setVersion(3);
                checkState(genesisBlock.getHash().equals(GENESIS_HASH), () ->
                        "invalid genesis hash");
            }
        }
        return genesisBlock;
    }
}
