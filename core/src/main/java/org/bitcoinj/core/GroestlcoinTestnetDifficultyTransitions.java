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

package org.bitcoinj.core;

import org.bitcoinj.base.BitcoinNetwork;
import org.bitcoinj.store.BlockStore;
import org.bitcoinj.store.BlockStoreException;

/**
 * Groestlcoin testnet difficulty rules.
 */
public class GroestlcoinTestnetDifficultyTransitions extends GroestlcoinDifficultyTransitions {
    protected GroestlcoinTestnetDifficultyTransitions(BitcoinNetwork network) {
        super(network);
    }

    @Override
    public void checkDifficultyTransitions(final StoredBlock storedPrev, final Block nextBlock,
                                           final BlockStore blockStore) throws VerificationException, BlockStoreException {
        if (nextBlock.time().getEpochSecond() >
                (storedPrev.getHeader().time().getEpochSecond() + NetworkParameters.TARGET_SPACING * 2)) {
            verifyDifficulty(nextBlock.difficultyTarget().asInteger(), storedPrev, nextBlock);
            return;
        } else if (storedPrev.getHeight() >= 99999) {
            super.checkDifficultyTransitions(storedPrev, nextBlock, blockStore);
        }
    }
}
