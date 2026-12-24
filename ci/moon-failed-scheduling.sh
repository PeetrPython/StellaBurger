#!/bin/sh
# Показывает события FailedScheduling в Moon от старых к новым.
# В столбце MESSAGE указано, почему Kubernetes не смог разместить под.
kubectl --context docker-desktop -n moon get events \
  --field-selector reason=FailedScheduling \
  --sort-by=.lastTimestamp
