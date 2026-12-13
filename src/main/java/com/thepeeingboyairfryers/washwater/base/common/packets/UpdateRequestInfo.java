package com.thepeeingboyairfryers.washwater.base.common.packets;

public interface UpdateRequestInfo {
    boolean isFullUpdate();
    short[] mustIncludePositions();

    UpdateRequestInfo FULL_UPDATE = new UpdateRequestInfo() {
        @Override
        public boolean isFullUpdate() {
            return true;
        }

        @Override
        public short[] mustIncludePositions() {
            return new short[0];
        }

        @Override
        public boolean onlyDirties() {
            return false;
        }
    };

    UpdateRequestInfo DIRTY_ONLY = new UpdateRequestInfo() {
        @Override
        public boolean isFullUpdate() {
            return false;
        }

        @Override
        public short[] mustIncludePositions() {
            return new short[0];
        }

        @Override
        public boolean onlyDirties() {
            return true;
        }
    };

    boolean onlyDirties();

    record MustIncludeUpdate(short[] positions) implements UpdateRequestInfo {
        @Override
        public boolean isFullUpdate() {
            return false;
        }

        @Override
        public short[] mustIncludePositions() {
            return positions;
        }

        @Override
        public boolean onlyDirties() {
            return false;
        }
    }
}
